package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.controller.api.dto.DeLijnStopSummaryDto;
import be.kdg.konnectandgo.controller.api.dto.ItineraryDto;
import be.kdg.konnectandgo.controller.api.dto.RouteStopDto;
import be.kdg.konnectandgo.controller.api.dto.TransitLegDto;
import be.kdg.konnectandgo.controller.api.dto.WalkLegDto;
import be.kdg.konnectandgo.domain.TransportType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class DeLijnService {

    private static final Logger log = LoggerFactory.getLogger(DeLijnService.class);
    private static final double WALK_SPEED_MPS = 1.4;
    private static final int FALLBACK_RIDE_SECONDS_PER_STOP = 90;
    private static final int DELAY_PENALTY_SECONDS = 60;

    private final RestClient deLijnClient;
    private final RestClient nominatimClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final OsrmRoutingService osrmRoutingService;

    private final int maxWalkMeters;
    private final int maxCandidateStops;
    private final int minTransferSeconds;
    private final boolean enableTransfers;
    private final int maxTransferLinesPerSide;

    private final TtlCache<String, List<RouteStopDto>> stopsForLineCache = new TtlCache<>(Duration.ofHours(12));
    private final TtlCache<String, Set<Integer>> linesForStopCache = new TtlCache<>(Duration.ofHours(12));
    private final TtlCache<String, Map<Integer, Set<String>>> lineDirectionsAtStopCache = new TtlCache<>(Duration.ofHours(12));
    private final TtlCache<String, double[]> geocodeCache = new TtlCache<>(Duration.ofHours(24));
    private final TtlCache<String, Double> osrmWalkCache = new TtlCache<>(Duration.ofHours(1));

    public DeLijnService(
            @Value("${delijn.api.subscription-key}") String subscriptionKey,
            OsrmRoutingService osrmRoutingService,
            @Value("${routing.max-walk-meters:800}") int maxWalkMeters,
            @Value("${routing.max-candidate-stops:5}") int maxCandidateStops,
            @Value("${routing.min-transfer-seconds:180}") int minTransferSeconds,
            @Value("${routing.enable-transfers:true}") boolean enableTransfers,
            @Value("${routing.max-transfer-lines-per-side:4}") int maxTransferLinesPerSide) {
        this.deLijnClient = RestClient.builder()
                .baseUrl("https://api.delijn.be/DLKernOpenData/api/v1")
                .defaultHeader("Ocp-Apim-Subscription-Key", subscriptionKey)
                .build();
        this.nominatimClient = RestClient.builder()
                .baseUrl("https://nominatim.openstreetmap.org")
                .defaultHeader("User-Agent", "KonnectAndGo/1.0")
                .build();
        this.osrmRoutingService = osrmRoutingService;
        this.maxWalkMeters = maxWalkMeters;
        this.maxCandidateStops = maxCandidateStops;
        this.minTransferSeconds = minTransferSeconds;
        this.enableTransfers = enableTransfers;
        this.maxTransferLinesPerSide = maxTransferLinesPerSide;
    }

    private record CandidateStop(RouteStopDto stop, int walkMeters, int walkSeconds) {}

    public DeLijnStopSummaryDto getStopSummary(String destination, TransportType transportType,
                                               String departureTime, String startingLocation,
                                               Double startLat, Double startLon,
                                               Double destLat, Double destLon) {
        if (!isSupportedByDeLijn(transportType)) {
            return null;
        }

        double[] destCoords;
        if (destLat != null && destLon != null) {
            destCoords = new double[]{destLat, destLon};
        } else if (destination != null && !destination.isBlank()) {
            destCoords = geocodeAddress(destination);
        } else {
            destCoords = null;
        }
        if (destCoords == null) return null;

        double[] originCoords;
        if (startLat != null && startLon != null) {
            originCoords = new double[]{startLat, startLon};
        } else {
            originCoords = (startingLocation != null && !startingLocation.isBlank())
                    ? geocodeAddress(startingLocation) : null;
        }
        if (originCoords == null) return null;

        log.info("Trip planning: origin={},{} dest={},{} transport={} time={}",
                originCoords[0], originCoords[1], destCoords[0], destCoords[1], transportType, departureTime);

        try {
            List<CandidateStop> originCandidates = findCandidateStops(originCoords[0], originCoords[1], "origin");
            List<CandidateStop> destCandidates = findCandidateStops(destCoords[0], destCoords[1], "dest");

            if (originCandidates.isEmpty() || destCandidates.isEmpty()) {
                log.warn("No candidate stops within {} m (origin={}, dest={})", maxWalkMeters, originCandidates.size(), destCandidates.size());
                return emptyResult(originCoords, destCoords);
            }

            LocalDateTime now = LocalDateTime.now();
            LocalDateTime targetDeparture = parseDepartureTime(departureTime, now);

            List<ItineraryDto> direct = findDirectItineraries(originCandidates, destCandidates, transportType, targetDeparture);
            log.info("Direct itineraries found: {}", direct.size());

            List<ItineraryDto> all = new ArrayList<>(direct);
            if (all.isEmpty() && enableTransfers) {
                List<ItineraryDto> transfers = findTransferItineraries(originCandidates, destCandidates, transportType, targetDeparture);
                log.info("Transfer itineraries found: {}", transfers.size());
                all.addAll(transfers);
            }

            all.sort(Comparator.comparingInt(ItineraryDto::totalSeconds));
            if (all.size() > 3) all = new ArrayList<>(all.subList(0, 3));

            String originName = originCandidates.get(0).stop().name();
            String destName = destCandidates.get(0).stop().name();

            log.info("Returning {} itineraries (top total: {}s)", all.size(),
                    all.isEmpty() ? -1 : all.get(0).totalSeconds());

            return new DeLijnStopSummaryDto(
                    all,
                    Collections.emptyList(),
                    originCoords[0], originCoords[1],
                    destCoords[0], destCoords[1],
                    destName,
                    originName
            );
        } catch (Exception e) {
            log.error("Trip planning failed: {}", e.getMessage(), e);
            return null;
        }
    }

    private DeLijnStopSummaryDto emptyResult(double[] originCoords, double[] destCoords) {
        return new DeLijnStopSummaryDto(
                Collections.emptyList(),
                Collections.emptyList(),
                originCoords[0], originCoords[1],
                destCoords[0], destCoords[1],
                "Destination",
                "Origin"
        );
    }

    private LocalDateTime parseDepartureTime(String departureTime, LocalDateTime now) {
        if (departureTime == null || departureTime.isBlank()) return now;
        try {
            java.time.LocalTime t = java.time.LocalTime.parse(departureTime);
            LocalDateTime candidate = now.toLocalDate().atTime(t);
            if (candidate.isBefore(now.minusMinutes(5))) {
                candidate = candidate.plusDays(1);
            }
            // De Lijn's real-time endpoint only returns the next ~hour of departures.
            // If the requested time is further out, anchor at now() so we still produce
            // an itinerary (the wait will reflect the gap from now, not from the
            // requested target).
            if (Duration.between(now, candidate).toMinutes() > 30) {
                log.info("Requested departure {} is >30 min ahead — anchoring search at now()", candidate);
                return now;
            }
            return candidate;
        } catch (Exception e) {
            return now;
        }
    }

    private List<CandidateStop> findCandidateStops(double lat, double lon, String label) {
        List<JsonNode> nearby = getNearestStops(lat, lon, 8);
        List<CandidateStop> candidates = new ArrayList<>();
        for (JsonNode stop : nearby) {
            String id = stop.path("id").asText(null);
            String name = stop.path("naam").asText("");
            JsonNode geo = stop.path("geoCoordinaat");
            double sLat = geo.path("latitude").asDouble(0);
            double sLon = geo.path("longitude").asDouble(0);
            if (id == null || sLat == 0 || sLon == 0) continue;

            Double walkKm = walkDistanceKm(lat, lon, sLat, sLon);
            if (walkKm == null) continue;

            int walkMeters = (int) Math.round(walkKm * 1000);
            if (walkMeters > maxWalkMeters) continue;

            int walkSeconds = (int) Math.round(walkMeters / WALK_SPEED_MPS);
            candidates.add(new CandidateStop(new RouteStopDto(id, name, sLat, sLon), walkMeters, walkSeconds));
        }
        candidates.sort(Comparator.comparingInt(CandidateStop::walkSeconds));
        if (candidates.size() > maxCandidateStops) {
            candidates = new ArrayList<>(candidates.subList(0, maxCandidateStops));
        }
        log.info("Candidate stops [{}]: {}", label, candidates.stream()
                .map(c -> c.stop().name() + " (" + c.walkMeters() + "m)")
                .collect(Collectors.joining(", ")));
        return candidates;
    }

    private Double walkDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        String key = String.format("%.4f,%.4f->%.4f,%.4f", lat1, lon1, lat2, lon2);
        Double cached = osrmWalkCache.get(key, () ->
                osrmRoutingService.getRouteDistanceKm(lat1, lon1, lat2, lon2, TransportType.WALK).orElse(null)
        );
        if (cached != null) return cached;
        // Fallback: haversine × 1.3 detour factor when OSRM is unavailable / rate-limited.
        double haversineKm = haversineKm(lat1, lon1, lat2, lon2);
        double estimate = haversineKm * 1.3;
        log.debug("OSRM unavailable, haversine fallback {} km", estimate);
        return estimate;
    }

    private double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double r = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * r * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private List<ItineraryDto> findDirectItineraries(List<CandidateStop> originCandidates, List<CandidateStop> destCandidates,
                                                     TransportType transportType, LocalDateTime targetDeparture) {
        List<ItineraryDto> results = new ArrayList<>();
        int pairsExplored = 0, pairsWithCommonLine = 0, legsBuilt = 0;
        for (CandidateStop origin : originCandidates) {
            Set<Integer> originLines = getLinesForStopCached(origin.stop().id());
            log.info("Lines at origin '{}' (id={}): {}", origin.stop().name(), origin.stop().id(), originLines);
            for (CandidateStop dest : destCandidates) {
                pairsExplored++;
                Set<Integer> destLines = getLinesForStopCached(dest.stop().id());
                if (pairsExplored <= originCandidates.size()) {
                    log.info("Lines at dest '{}' (id={}): {}", dest.stop().name(), dest.stop().id(), destLines);
                }
                Set<Integer> common = new HashSet<>(originLines);
                common.retainAll(destLines);
                if (common.isEmpty()) continue;
                pairsWithCommonLine++;
                log.info("Common lines for '{}' → '{}': {}", origin.stop().name(), dest.stop().name(), common);

                for (int lineNum : common) {
                    if (!matchesTransportType(lineNum, transportType)) continue;

                    Optional<BuiltLeg> built = buildTransitLeg(lineNum, origin.stop(), dest.stop(),
                            targetDeparture.plusSeconds(origin.walkSeconds()));
                    if (built.isEmpty()) {
                        log.info("Line {} {}→{} rejected (no valid direction or no upcoming departure)",
                                lineNum, origin.stop().name(), dest.stop().name());
                        continue;
                    }
                    legsBuilt++;

                    BuiltLeg leg = built.get();
                    LocalDateTime arriveAtBoard = targetDeparture.plusSeconds(origin.walkSeconds());
                    int waitSec = (int) Math.max(0, Duration.between(arriveAtBoard, leg.boardDeparture()).getSeconds());

                    int score = origin.walkSeconds() + waitSec + leg.leg().rideSeconds() + dest.walkSeconds()
                            + (leg.leg().delayed() ? DELAY_PENALTY_SECONDS : 0);

                    int total = origin.walkSeconds() + waitSec + leg.leg().rideSeconds() + dest.walkSeconds();

                    results.add(new ItineraryDto(
                            total,
                            waitSec,
                            new WalkLegDto(origin.walkMeters(), origin.walkSeconds(), origin.stop()),
                            List.of(leg.leg()),
                            new WalkLegDto(dest.walkMeters(), dest.walkSeconds(), dest.stop())
                    ));
                    log.info("Direct itin: line {} {}→{} total={}s (walk {}s + wait {}s + ride {}s + walk {}s)",
                            lineNum, origin.stop().name(), dest.stop().name(),
                            total, origin.walkSeconds(), waitSec, leg.leg().rideSeconds(), dest.walkSeconds());
                }
            }
        }
        log.info("Direct search summary: {} pairs explored, {} had common lines, {} legs built, {} itineraries produced",
                pairsExplored, pairsWithCommonLine, legsBuilt, results.size());
        return results;
    }

    private record BuiltLeg(TransitLegDto leg, LocalDateTime boardDeparture) {}

    private Optional<BuiltLeg> buildTransitLeg(int lineNum, RouteStopDto boardStop, RouteStopDto alightStop,
                                               LocalDateTime earliestBoarding) {
        // Prefer directions actually served at the board stop (cached from lijnrichtingen),
        // but always include both as a safety net — the lijnrichtingen endpoint occasionally
        // returns incomplete data and we'd rather pay one 404 than miss a valid route.
        Set<String> dirsAtBoard = new HashSet<>(getLineDirectionsAtStopCached(boardStop.id()).getOrDefault(lineNum, Set.of()));
        dirsAtBoard.add("HEEN");
        dirsAtBoard.add("TERUG");
        for (String direction : dirsAtBoard) {
            List<RouteStopDto> lineStops = getStopsForLineCached(lineNum, direction);
            if (lineStops.isEmpty()) continue;

            int boardIdx = findStopIndex(lineStops, boardStop);
            int alightIdx = findStopIndex(lineStops, alightStop);
            if (boardIdx == -1 || alightIdx == -1 || boardIdx >= alightIdx) continue;

            List<JsonNode> departures = getRealTimeDeparturesRaw(boardStop.id(), lineNum);
            JsonNode chosen = null;
            LocalDateTime chosenDep = null;
            for (JsonNode d : departures) {
                LocalDateTime depTime = parseDepartureTimestamp(d);
                if (depTime == null) continue;
                if (!depTime.isBefore(earliestBoarding)) {
                    chosen = d;
                    chosenDep = depTime;
                    break;
                }
            }
            if (chosen == null) continue;

            String scheduled = chosen.path("dienstregelingTijdstip").asText(null);
            String realTime = chosen.path("real-timeTijdstip").asText(scheduled);
            boolean delayed = scheduled != null && realTime != null && !scheduled.equals(realTime);
            String lineDest = chosen.path("bestemming").asText("");
            long ritnummer = chosen.path("ritnummer").asLong(0);

            int stopsBetween = alightIdx - boardIdx;
            int rideSeconds = estimateRideSeconds(alightStop.id(), lineNum, ritnummer, scheduled, stopsBetween);

            List<RouteStopDto> intermediate = new ArrayList<>(lineStops.subList(boardIdx, alightIdx + 1));

            TransitLegDto leg = new TransitLegDto(
                    String.valueOf(lineNum),
                    lineDest,
                    direction,
                    boardStop,
                    alightStop,
                    scheduled,
                    realTime,
                    delayed,
                    rideSeconds,
                    stopsBetween,
                    intermediate,
                    new ArrayList<>(lineStops)
            );
            return Optional.of(new BuiltLeg(leg, chosenDep));
        }
        return Optional.empty();
    }

    private LocalDateTime parseDepartureTimestamp(JsonNode departure) {
        String rt = departure.path("real-timeTijdstip").asText(null);
        String sch = departure.path("dienstregelingTijdstip").asText(null);
        String pick = (rt != null && !rt.isBlank()) ? rt : sch;
        if (pick == null) return null;
        try {
            return LocalDateTime.parse(pick);
        } catch (Exception e) {
            return null;
        }
    }

    private int estimateRideSeconds(String alightStopId, int lineNum, long ritnummer, String boardScheduled, int stopsBetween) {
        if (ritnummer > 0 && boardScheduled != null) {
            try {
                List<JsonNode> alightPassings = getRealTimeDeparturesRaw(alightStopId, lineNum);
                for (JsonNode d : alightPassings) {
                    if (d.path("ritnummer").asLong(0) == ritnummer) {
                        String alightScheduled = d.path("dienstregelingTijdstip").asText(null);
                        if (alightScheduled != null) {
                            LocalDateTime board = LocalDateTime.parse(boardScheduled);
                            LocalDateTime alight = LocalDateTime.parse(alightScheduled);
                            long secs = Duration.between(board, alight).getSeconds();
                            if (secs > 0) return (int) secs;
                        }
                    }
                }
            } catch (Exception e) {
                log.debug("Trip match failed for line {} rit {}: {}", lineNum, ritnummer, e.getMessage());
            }
        }
        return Math.max(60, stopsBetween * FALLBACK_RIDE_SECONDS_PER_STOP);
    }

    private List<ItineraryDto> findTransferItineraries(List<CandidateStop> originCandidates, List<CandidateStop> destCandidates,
                                                       TransportType transportType, LocalDateTime targetDeparture) {
        Map<Integer, List<CandidateStop>> originLineToStops = new HashMap<>();
        for (CandidateStop c : originCandidates) {
            for (int l : getLinesForStopCached(c.stop().id())) {
                if (!matchesTransportType(l, transportType)) continue;
                originLineToStops.computeIfAbsent(l, k -> new ArrayList<>()).add(c);
            }
        }
        Map<Integer, List<CandidateStop>> destLineToStops = new HashMap<>();
        for (CandidateStop c : destCandidates) {
            for (int l : getLinesForStopCached(c.stop().id())) {
                if (!matchesTransportType(l, transportType)) continue;
                destLineToStops.computeIfAbsent(l, k -> new ArrayList<>()).add(c);
            }
        }

        List<Integer> originLines = originLineToStops.keySet().stream().limit(maxTransferLinesPerSide).collect(Collectors.toList());
        List<Integer> destLines = destLineToStops.keySet().stream().limit(maxTransferLinesPerSide).collect(Collectors.toList());

        List<ItineraryDto> results = new ArrayList<>();
        for (int l1 : originLines) {
            Set<String> l1AllIds = lineStopIdSet(l1);
            for (int l2 : destLines) {
                if (l1 == l2) continue;
                Set<String> l2AllIds = lineStopIdSet(l2);
                Set<String> shared = new HashSet<>(l1AllIds);
                shared.retainAll(l2AllIds);
                if (shared.isEmpty()) continue;

                for (String transferId : shared) {
                    RouteStopDto transferStop = lookupStopOnLine(l1, transferId);
                    if (transferStop == null) continue;

                    for (CandidateStop origin : originLineToStops.get(l1)) {
                        Optional<BuiltLeg> first = buildTransitLeg(l1, origin.stop(), transferStop,
                                targetDeparture.plusSeconds(origin.walkSeconds()));
                        if (first.isEmpty()) continue;
                        LocalDateTime arriveTransfer = first.get().boardDeparture().plusSeconds(first.get().leg().rideSeconds());

                        for (CandidateStop dest : destLineToStops.get(l2)) {
                            Optional<BuiltLeg> second = buildTransitLeg(l2, transferStop, dest.stop(),
                                    arriveTransfer.plusSeconds(minTransferSeconds));
                            if (second.isEmpty()) continue;

                            LocalDateTime arriveAtBoard = targetDeparture.plusSeconds(origin.walkSeconds());
                            int waitSec = (int) Math.max(0, Duration.between(arriveAtBoard, first.get().boardDeparture()).getSeconds());
                            int transferWait = (int) Math.max(0, Duration.between(arriveTransfer, second.get().boardDeparture()).getSeconds());

                            int total = origin.walkSeconds()
                                    + waitSec
                                    + first.get().leg().rideSeconds()
                                    + transferWait
                                    + second.get().leg().rideSeconds()
                                    + dest.walkSeconds();

                            results.add(new ItineraryDto(
                                    total,
                                    waitSec,
                                    new WalkLegDto(origin.walkMeters(), origin.walkSeconds(), origin.stop()),
                                    List.of(first.get().leg(), second.get().leg()),
                                    new WalkLegDto(dest.walkMeters(), dest.walkSeconds(), dest.stop())
                            ));
                            log.debug("Transfer itin: line {} via {} → line {} total={}s",
                                    l1, transferStop.name(), l2, total);
                        }
                    }
                }
            }
        }
        return results;
    }

    private Set<String> lineStopIdSet(int lineNumber) {
        Set<String> ids = new HashSet<>();
        Stream.concat(
                getStopsForLineCached(lineNumber, "HEEN").stream(),
                getStopsForLineCached(lineNumber, "TERUG").stream()
        ).forEach(s -> ids.add(s.id()));
        return ids;
    }

    private RouteStopDto lookupStopOnLine(int lineNumber, String stopId) {
        for (String dir : List.of("HEEN", "TERUG")) {
            for (RouteStopDto s : getStopsForLineCached(lineNumber, dir)) {
                if (s.id().equals(stopId)) return s;
            }
        }
        return null;
    }

    private int findStopIndex(List<RouteStopDto> stops, RouteStopDto target) {
        for (int i = 0; i < stops.size(); i++) {
            if (matchesStopId(stops.get(i).id(), target.id())) return i;
        }
        for (int i = 0; i < stops.size(); i++) {
            if (matchesStopName(stops.get(i).name(), target.name())) return i;
        }
        int best = -1;
        double bestDist = Double.MAX_VALUE;
        for (int i = 0; i < stops.size(); i++) {
            RouteStopDto s = stops.get(i);
            double dLat = s.lat() - target.lat();
            double dLon = s.lon() - target.lon();
            double d = dLat * dLat + dLon * dLon;
            if (d < bestDist) {
                bestDist = d;
                best = i;
            }
        }
        return bestDist < 5e-7 ? best : -1;
    }

    private boolean matchesTransportType(int lineNumber, TransportType transportType) {
        // The De Lijn line numbering doesn't cleanly split bus vs tram by < 100 /
        // >= 100 — many Antwerp buses are 2-digit. We accept every line and let
        // the itinerary scoring rank options. Frontend can label by line metadata
        // when De Lijn returns the actual vervoertype in the doorkomsten payload.
        return true;
    }

    private Set<Integer> getLinesForStopCached(String stopId) {
        Set<Integer> cached = linesForStopCache.get(stopId, () -> getLinesForStop(stopId));
        return cached != null ? cached : Collections.emptySet();
    }

    private Map<Integer, Set<String>> getLineDirectionsAtStopCached(String stopId) {
        Map<Integer, Set<String>> cached = lineDirectionsAtStopCache.get(stopId, () -> getLineDirectionsAtStop(stopId));
        return cached != null ? cached : Collections.emptyMap();
    }

    private Map<Integer, Set<String>> getLineDirectionsAtStop(String stopId) {
        try {
            String raw = deLijnClient.get()
                    .uri("/haltes/1/{stopId}/lijnrichtingen", stopId)
                    .retrieve()
                    .body(String.class);
            JsonNode response = objectMapper.readTree(raw);
            Map<Integer, Set<String>> result = new HashMap<>();
            JsonNode arr = response.path("lijnrichtingen");
            if (arr.isArray()) {
                for (JsonNode l : arr) {
                    int line = l.path("lijnnummer").asInt(-1);
                    String dir = l.path("richting").asText(null);
                    if (line > 0 && dir != null) {
                        result.computeIfAbsent(line, k -> new HashSet<>()).add(dir);
                    }
                }
            }
            // Don't cache empty maps — they pollute future lookups for 12 hours.
            return result.isEmpty() ? null : result;
        } catch (Exception e) {
            log.debug("Failed to fetch line-directions for stop {}: {}", stopId, e.getMessage());
            return null;
        }
    }

    private List<RouteStopDto> getStopsForLineCached(int lineNumber, String direction) {
        List<RouteStopDto> cached = stopsForLineCache.get(lineNumber + ":" + direction, () -> getStopsForLine(lineNumber, direction));
        return cached != null ? cached : Collections.emptyList();
    }

    private List<JsonNode> getRealTimeDeparturesRaw(String stopId, Integer filterLine) {
        if (stopId == null) return Collections.emptyList();
        String path = "/haltes/1/" + stopId + "/real-time";
        try {
            String raw = deLijnClient.get().uri(path).retrieve().body(String.class);
            JsonNode response = objectMapper.readTree(raw);
            if (response == null) return Collections.emptyList();
            JsonNode halteDoorkomsten = response.path("halteDoorkomsten");
            if (!halteDoorkomsten.isArray() || halteDoorkomsten.isEmpty()) return Collections.emptyList();
            JsonNode doorkomsten = halteDoorkomsten.get(0).path("doorkomsten");
            if (!doorkomsten.isArray()) return Collections.emptyList();

            List<JsonNode> result = new ArrayList<>();
            for (JsonNode d : doorkomsten) {
                if ("CANCELLED".equals(d.path("status").asText(""))) continue;
                if (filterLine != null && d.path("lijnnummer").asInt() != filterLine) continue;
                result.add(d);
            }
            result.sort(Comparator.comparing(d -> d.path("dienstregelingTijdstip").asText("")));
            return result;
        } catch (Exception e) {
            log.warn("getRealTimeDeparturesRaw failed for stop {}: {}", stopId, e.getMessage());
            return Collections.emptyList();
        }
    }

    private Set<Integer> getLinesForStop(String stopId) {
        try {
            String raw = deLijnClient.get()
                    .uri("/haltes/1/{stopId}/lijnrichtingen", stopId)
                    .retrieve()
                    .body(String.class);

            JsonNode response = objectMapper.readTree(raw);
            Set<Integer> lines = new HashSet<>();
            JsonNode lijnrichtingen = response.path("lijnrichtingen");
            if (lijnrichtingen.isArray()) {
                for (JsonNode l : lijnrichtingen) {
                    lines.add(l.path("lijnnummer").asInt());
                }
            }
            // Return null on empty so a transient API hiccup isn't cached for 12 hours.
            return lines.isEmpty() ? null : lines;
        } catch (Exception e) {
            log.warn("Failed to get lines for stop {}: {}", stopId, e.getMessage());
            return null;
        }
    }

    private double[] geocodeAddress(String address) {
        if (address == null || address.isBlank()) return null;
        return geocodeCache.get(address.toLowerCase().trim(), () -> geocodeAddressRaw(address));
    }

    private double[] geocodeAddressRaw(String address) {
        try {
            String raw = nominatimClient.get()
                    .uri("/search?q={q}&format=json&limit=1&countrycodes=be", address + ", Belgium")
                    .retrieve()
                    .body(String.class);

            JsonNode result = objectMapper.readTree(raw);

            if (result != null && result.isArray() && !result.isEmpty()) {
                double lat = result.get(0).path("lat").asDouble();
                double lon = result.get(0).path("lon").asDouble();
                log.info("Geocoded '{}' → lat={}, lon={}", address, lat, lon);
                return new double[]{lat, lon};
            }

            log.warn("Nominatim returned no results for '{}', trying fallback...", address);
            String[] parts = address.split(",");
            if (parts.length > 1) {
                String fallbackAddress = parts[parts.length - 1].trim();
                raw = nominatimClient.get()
                        .uri("/search?q={q}&format=json&limit=1&countrycodes=be", fallbackAddress + ", Belgium")
                        .retrieve()
                        .body(String.class);
                result = objectMapper.readTree(raw);
                if (result != null && result.isArray() && !result.isEmpty()) {
                    double lat = result.get(0).path("lat").asDouble();
                    double lon = result.get(0).path("lon").asDouble();
                    log.info("Geocoded fallback '{}' → lat={}, lon={}", fallbackAddress, lat, lon);
                    return new double[]{lat, lon};
                }
            }
            return null;
        } catch (Exception e) {
            log.warn("Geocoding failed for '{}': {}", address, e.getMessage());
            return null;
        }
    }

    private List<JsonNode> getNearestStops(double lat, double lon, int maxCount) {
        try {
            String raw = deLijnClient.get()
                    .uri("/haltes/indebuurt/{latlng}", lat + "," + lon)
                    .retrieve()
                    .body(String.class);

            JsonNode response = objectMapper.readTree(raw);
            if (response == null) return Collections.emptyList();

            JsonNode haltes = response.path("haltes");
            if (!haltes.isArray() || haltes.isEmpty()) return Collections.emptyList();

            List<JsonNode> result = new ArrayList<>();
            for (int i = 0; i < Math.min(maxCount, haltes.size()); i++) {
                result.add(haltes.get(i));
            }
            return result;
        } catch (Exception e) {
            log.warn("Failed to get nearby stops: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private List<RouteStopDto> getStopsForLine(int lineNumber, String richting) {
        try {
            String raw = deLijnClient.get()
                    .uri("/lijnen/1/{lineNumber}/lijnrichtingen/{richting}/haltes", lineNumber, richting)
                    .retrieve()
                    .body(String.class);
            JsonNode response = objectMapper.readTree(raw);
            List<RouteStopDto> stops = new ArrayList<>();
            JsonNode haltes = response.path("haltes");
            if (!haltes.isArray()) return null;
            for (JsonNode h : haltes) {
                String id = h.path("haltenummer").asText(null);
                if (id == null || id.isBlank()) id = h.path("id").asText(null);
                String name = h.path("naam").asText("");
                if (name.isBlank()) name = h.path("omschrijving").asText(
                        h.path("omschrijvingLang").asText(""));
                double lat = h.path("geoCoordinaat").path("latitude").asDouble(0);
                double lon = h.path("geoCoordinaat").path("longitude").asDouble(0);
                if (lat != 0 && lon != 0 && id != null) stops.add(new RouteStopDto(id, name, lat, lon));
            }
            // Return null on empty so a transient failure isn't cached for 12 hours.
            return stops.isEmpty() ? null : stops;
        } catch (Exception e) {
            // Expected for express/regional lines that don't exist in entity 1 with this
            // direction; the search just skips them. Keep at debug to avoid log noise.
            log.debug("No stops for line {} {} (filtered): {}", lineNumber, richting, e.getMessage());
            return null;
        }
    }

    private boolean matchesStopId(String stopId, String targetId) {
        if (stopId == null || targetId == null || stopId.isBlank() || targetId.isBlank()) return false;
        return stopId.equals(targetId) || stopId.endsWith("_" + targetId) || targetId.endsWith("_" + stopId);
    }

    private boolean matchesStopName(String stopName, String searchName) {
        if (stopName == null || searchName == null) return false;
        String a = stopName.toLowerCase().trim();
        String b = searchName.toLowerCase().trim();
        return !b.isBlank() && (a.contains(b) || b.contains(a));
    }

    private boolean isSupportedByDeLijn(TransportType type) {
        return type == TransportType.TRAM || type == TransportType.BUS;
    }

    public List<RouteStopDto> getStopsForLinePublic(int lineNumber) {
        log.info("Fetching stops for line number: {}", lineNumber);
        for (String richting : List.of("HEEN", "TERUG")) {
            List<RouteStopDto> lineStops = getStopsForLineCached(lineNumber, richting);
            if (!lineStops.isEmpty()) {
                return lineStops;
            }
        }
        log.warn("No stops found for line {}", lineNumber);
        return Collections.emptyList();
    }
}
