package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.controller.api.dto.DeLijnDepartureDto;
import be.kdg.konnectandgo.controller.api.dto.DeLijnStopSummaryDto;
import be.kdg.konnectandgo.controller.api.dto.RouteStopDto;
import be.kdg.konnectandgo.domain.TransportType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DeLijnService {

    private static final Logger log = LoggerFactory.getLogger(DeLijnService.class);

    private final RestClient deLijnClient;
    private final RestClient nominatimClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DeLijnService(@Value("${delijn.api.subscription-key}") String subscriptionKey) {
        this.deLijnClient = RestClient.builder()
                .baseUrl("https://api.delijn.be/DLKernOpenData/api/v1")
                .defaultHeader("Ocp-Apim-Subscription-Key", subscriptionKey)
                .build();
        this.nominatimClient = RestClient.builder()
                .baseUrl("https://nominatim.openstreetmap.org")
                .defaultHeader("User-Agent", "KonnectAndGo/1.0")
                .build();
    }

    public DeLijnStopSummaryDto getStopSummary(String destination, TransportType transportType,
                                               String departureTime, String startingLocation,
                                               Double startLat, Double startLon) {
        if (!isSupportedByDeLijn(transportType)) {
            return null;
        }

        double[] destCoords = geocodeAddress(destination);
        if (destCoords == null) return null;

        // Fetch several nearby destination stops in one call — first is the primary (for departures/map),
        // the rest widen the set of lines we consider "reachable" at the destination.
        List<JsonNode> nearbyDestStops = getNearestStops(destCoords[0], destCoords[1], 5);
        if (nearbyDestStops.isEmpty()) return null;
        JsonNode nearestStop = nearbyDestStops.get(0);

        String stopId = nearestStop.path("id").asText();
        String stopName = nearestStop.path("naam").asText("Unknown stop");
        int distance = nearestStop.path("afstand").asInt(0);
        String realTimeUrl = extractLinkUrl(nearestStop, "real-time");

        double stopLat = nearestStop.path("geoCoordinaat").path("latitude").asDouble(0);
        double stopLon = nearestStop.path("geoCoordinaat").path("longitude").asDouble(0);
        if (stopLat == 0 || stopLon == 0) {
            stopLat = destCoords[0];
            stopLon = destCoords[1];
        }

        double[] originCoords;
        if (startLat != null && startLon != null) {
            originCoords = new double[]{startLat, startLon};
            log.info("Using provided coordinates for origin: lat={}, lon={}", startLat, startLon);
        } else {
            originCoords = (startingLocation != null && !startingLocation.isBlank())
                    ? geocodeAddress(startingLocation) : null;
        }

        // Union lines from all nearby destination stops — the direct bus may serve a different
        // stop than the single nearest one (e.g. Ekeren Districtshuis vs Ekeren Markt).
        Set<Integer> exitLines = new HashSet<>();
        for (JsonNode ds : nearbyDestStops) {
            exitLines.addAll(getLinesForStop(ds.path("id").asText()));
        }
        log.info("Exit lines (union of {} nearby dest stops): {}", nearbyDestStops.size(), exitLines);

        // Scan nearby origin stops to find one that shares a bus/tram line with the exit area.
        // The nearest physical stop is often a metro platform that doesn't serve surface lines.
        JsonNode originStop = null;
        Set<Integer> directLines = Collections.emptySet();
        if (originCoords != null) {
            List<JsonNode> originCandidates = getNearestStops(originCoords[0], originCoords[1], 10);
            for (JsonNode candidate : originCandidates) {
                String candidateId = candidate.path("id").asText();
                Set<Integer> candidateLines = getLinesForStop(candidateId);
                Set<Integer> common = new HashSet<>(candidateLines);
                common.retainAll(exitLines);
                if (!common.isEmpty()) {
                    originStop = candidate;
                    directLines = common;
                    log.info("Selected origin stop {} '{}' with direct lines: {}",
                            candidateId, candidate.path("naam").asText(), common);
                    break;
                }
            }
            // Fall back to the single nearest stop when no direct-line match is found
            if (originStop == null && !originCandidates.isEmpty()) {
                originStop = originCandidates.get(0);
                log.info("No direct-line origin stop found; using nearest: {} '{}'",
                        originStop.path("id").asText(), originStop.path("naam").asText());
            }
        }

        Double originStopLat = null, originStopLon = null;
        String originStopName = null;
        if (originStop != null) {
            originStopLat = originStop.path("geoCoordinaat").path("latitude").asDouble(0);
            originStopLon = originStop.path("geoCoordinaat").path("longitude").asDouble(0);
            if (originStopLat == 0 || originStopLon == 0) {
                originStopLat = originCoords[0];
                originStopLon = originCoords[1];
            }
            originStopName = originStop.path("naam").asText("Origin stop");
        }

        List<DeLijnDepartureDto> departures = getRealTimeDepartures(realTimeUrl, departureTime, directLines);
        List<String> interruptions = getInterruptions(stopId);

        Double originLat = originCoords != null ? originCoords[0] : null;
        Double originLon = originCoords != null ? originCoords[1] : null;

        List<RouteStopDto> primaryRouteStops = null;
        List<RouteStopDto> secondaryRouteStops = null;

        if (originStop != null && !directLines.isEmpty()) {
            String originStopId = originStop.path("id").asText(null);
            String exitStopId   = nearestStop.path("id").asText(null);

            // Use directLines (lines serving both origin and exit stop) for route drawing
            List<Integer> lineNums = new ArrayList<>(directLines).stream()
                    .limit(2).collect(Collectors.toList());
            log.info("Route line numbers (direct): {} | Board: id={} name='{}' | Exit: id={} name='{}'",
                    lineNums, originStopId, originStopName, exitStopId, stopName);

            List<List<RouteStopDto>> routeOptions = new ArrayList<>();
            for (int lineNum : lineNums) {
                for (String richting : List.of("HEEN", "TERUG")) {
                    List<RouteStopDto> lineStops = getStopsForLine(lineNum, richting);
                    if (lineStops.isEmpty()) continue;
                    List<RouteStopDto> segment = findRouteSegment(
                            lineStops, originStopId, originStopName, exitStopId, stopName,
                            originCoords[0], originCoords[1], destCoords[0], destCoords[1]);
                    log.info("Segment for line {} {}: {} stops", lineNum, richting, segment.size());
                    if (!segment.isEmpty()) {
                        routeOptions.add(segment);
                        break;
                    }
                }
                if (routeOptions.size() == 2) break;
            }

            if (!routeOptions.isEmpty()) primaryRouteStops = routeOptions.get(0);
            if (routeOptions.size() > 1) secondaryRouteStops = routeOptions.get(1);
        }

        return new DeLijnStopSummaryDto(stopName, distance, departures, interruptions,
                stopLat, stopLon, destCoords[0], destCoords[1],
                originLat, originLon, originStopLat, originStopLon, originStopName,
                primaryRouteStops, secondaryRouteStops);
    }

    private Set<Integer> resolveDirectLines(JsonNode originStop, String destinationStopId) {
        if (originStop == null) return Collections.emptySet();
        try {
            String originStopId = originStop.path("id").asText();
            Set<Integer> common = new java.util.HashSet<>(getLinesForStop(originStopId));
            common.retainAll(getLinesForStop(destinationStopId));
            return common;
        } catch (Exception e) {
            log.warn("Failed to resolve direct lines: {}", e.getMessage());
            return Collections.emptySet();
        }
    }

    private Set<Integer> getLinesForStop(String stopId) {
        try {
            String raw = deLijnClient.get()
                    .uri("/haltes/1/{stopId}/lijnrichtingen", stopId)
                    .retrieve()
                    .body(String.class);

            JsonNode response = objectMapper.readTree(raw);
            Set<Integer> lines = new java.util.HashSet<>();
            JsonNode lijnrichtingen = response.path("lijnrichtingen");
            if (lijnrichtingen.isArray()) {
                for (JsonNode l : lijnrichtingen) {
                    lines.add(l.path("lijnnummer").asInt());
                }
            }
            return lines;
        } catch (Exception e) {
            log.warn("Failed to get lines for stop {}: {}", stopId, e.getMessage());
            return Collections.emptySet();
        }
    }

    private double[] geocodeAddress(String address) {
        try {
            String raw = nominatimClient.get()
                    .uri("/search?q={q}&format=json&limit=1&countrycodes=be", address + ", Belgium")
                    .retrieve()
                    .body(String.class);

            JsonNode result = objectMapper.readTree(raw);

            if (result == null || !result.isArray() || result.isEmpty()) {
                log.warn("Nominatim returned no results for: {}", address);
                return null;
            }

            double lat = result.get(0).path("lat").asDouble();
            double lon = result.get(0).path("lon").asDouble();
            log.info("Geocoded '{}' → lat={}, lon={}", address, lat, lon);
            return new double[]{lat, lon};
        } catch (Exception e) {
            log.warn("Geocoding failed for '{}': {}", address, e.getMessage());
            return null;
        }
    }

    private JsonNode getNearestStop(double lat, double lon) {
        List<JsonNode> stops = getNearestStops(lat, lon, 1);
        return stops.isEmpty() ? null : stops.get(0);
    }

    private List<JsonNode> getNearestStops(double lat, double lon, int maxCount) {
        try {
            String raw = deLijnClient.get()
                    .uri("/haltes/indebuurt/{latlng}", lat + "," + lon)
                    .retrieve()
                    .body(String.class);

            JsonNode response = objectMapper.readTree(raw);
            log.info("Nearby stops response: {}", response);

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

    private String extractLinkUrl(JsonNode stop, String rel) {
        JsonNode links = stop.path("links");
        if (links.isArray()) {
            for (JsonNode link : links) {
                if (rel.equals(link.path("rel").asText())) {
                    String fullUrl = link.path("url").asText(null);
                    if (fullUrl != null) {
                        return fullUrl.replace("https://api.delijn.be/DLKernOpenData/api/v1", "");
                    }
                }
            }
        }
        return null;
    }

    private List<DeLijnDepartureDto> getRealTimeDepartures(String realTimePath, String departureTime, Set<Integer> directLines) {
        if (realTimePath == null) return Collections.emptyList();

        java.time.LocalTime targetTime = null;
        if (departureTime != null && !departureTime.isBlank()) {
            try {
                targetTime = java.time.LocalTime.parse(departureTime);
            } catch (Exception ignored) {}
        }

        try {
            String raw = deLijnClient.get()
                    .uri(realTimePath)
                    .retrieve()
                    .body(String.class);

            JsonNode response = objectMapper.readTree(raw);

            if (response == null) return Collections.emptyList();

            List<DeLijnDepartureDto> departures = new ArrayList<>();
            JsonNode halteDoorkomsten = response.path("halteDoorkomsten");
            if (!halteDoorkomsten.isArray() || halteDoorkomsten.isEmpty()) return Collections.emptyList();

            JsonNode doorkomsten = halteDoorkomsten.get(0).path("doorkomsten");
            if (!doorkomsten.isArray()) return Collections.emptyList();

            for (JsonNode d : doorkomsten) {
                if (departures.size() >= 2) break;
                String status = d.path("status").asText("");
                if ("CANCELLED".equals(status)) continue;
                String scheduled = d.path("dienstregelingTijdstip").asText(null);

                if (targetTime != null && scheduled != null) {
                    try {
                        java.time.LocalTime busTime = java.time.LocalDateTime.parse(scheduled).toLocalTime();
                        if (busTime.isBefore(targetTime.minusMinutes(10))) continue;
                    } catch (Exception ignored) {}
                }

                int lineNumberInt = d.path("lijnnummer").asInt();
                String lineNumber = String.valueOf(lineNumberInt);
                String dest = d.path("bestemming").asText(null);
                String realTime = d.path("real-timeTijdstip").asText(scheduled);
                boolean delayed = realTime != null && scheduled != null && !realTime.equals(scheduled);
                boolean direct = !directLines.isEmpty() && directLines.contains(lineNumberInt);
                departures.add(new DeLijnDepartureDto(lineNumber, dest, scheduled, realTime, delayed, direct));
            }
            return departures;
        } catch (Exception e) {
            log.warn("Failed to get real-time for {}: {}", realTimePath, e.getMessage());
            return Collections.emptyList();
        }
    }

    private List<String> getInterruptions(String stopId) {
        if (stopId == null || stopId.isBlank()) return Collections.emptyList();
        try {
            String raw = deLijnClient.get()
                    .uri("/haltes/lijst/1_{stopId}/storingen", stopId)
                    .retrieve()
                    .body(String.class);

            JsonNode response = objectMapper.readTree(raw);
            log.info("Interruptions response: {}", response);

            if (response == null) return Collections.emptyList();

            List<String> messages = new ArrayList<>();
            JsonNode storingen = response.isArray() ? response : response.path("storingen");
            if (!storingen.isArray()) return Collections.emptyList();

            for (JsonNode s : storingen) {
                if (messages.size() >= 3) break;
                String msg = s.path("omschrijving").asText(s.path("title").asText(null));
                if (msg != null && !msg.isBlank()) messages.add(msg);
            }
            return messages;
        } catch (Exception e) {
            log.warn("Failed to get interruptions: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private Map<Integer, List<String>> getLijnrichtingenAtStop(String stopId) {
        if (stopId == null || stopId.isBlank()) return Collections.emptyMap();
        try {
            String raw = deLijnClient.get()
                    .uri("/haltes/1/{stopId}/lijnrichtingen", stopId)
                    .retrieve()
                    .body(String.class);
            log.info("Lijnrichtingen raw for stop {}: {}", stopId,
                    raw.length() > 400 ? raw.substring(0, 400) : raw);
            JsonNode response = objectMapper.readTree(raw);
            Map<Integer, List<String>> result = new HashMap<>();
            JsonNode lijnrichtingen = response.path("lijnrichtingen");
            if (lijnrichtingen.isArray()) {
                for (JsonNode l : lijnrichtingen) {
                    int lineNum = l.path("lijnnummer").asInt(-1);
                    String richting = l.path("richting").asText(null);
                    if (lineNum > 0 && richting != null) {
                        result.computeIfAbsent(lineNum, k -> new ArrayList<>()).add(richting);
                    }
                }
            }
            return result;
        } catch (Exception e) {
            log.warn("Failed to get lijnrichtingen for stop {}: {}", stopId, e.getMessage());
            return Collections.emptyMap();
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
            if (!haltes.isArray()) {
                log.warn("No 'haltes' array for line {} {} — raw: {}", lineNumber, richting,
                        raw.length() > 200 ? raw.substring(0, 200) : raw);
                return Collections.emptyList();
            }
            boolean firstLogged = false;
            for (JsonNode h : haltes) {
                if (!firstLogged) {
                    log.info("Line {} {} first stop raw: {}", lineNumber, richting,
                            h.toString().length() > 300 ? h.toString().substring(0, 300) : h.toString());
                    firstLogged = true;
                }
                String id = h.path("haltenummer").asText(null);
                if (id == null || id.isBlank()) id = h.path("id").asText(null);
                String name = h.path("naam").asText("");
                if (name.isBlank()) name = h.path("omschrijving").asText(
                        h.path("omschrijvingLang").asText(""));
                double lat = h.path("geoCoordinaat").path("latitude").asDouble(0);
                double lon = h.path("geoCoordinaat").path("longitude").asDouble(0);
                if (lat != 0 && lon != 0) stops.add(new RouteStopDto(id, name, lat, lon));
            }
            if (!stops.isEmpty()) {
                log.info("Line {} {} → {} stops. First: '{}' id={}, Last: '{}' id={}",
                        lineNumber, richting, stops.size(),
                        stops.get(0).name(), stops.get(0).id(),
                        stops.get(stops.size() - 1).name(), stops.get(stops.size() - 1).id());
            } else {
                log.warn("Line {} {}: haltes array present but no stops with coordinates", lineNumber, richting);
            }
            return stops;
        } catch (Exception e) {
            log.warn("Failed to get stops for line {} {}: {}", lineNumber, richting, e.getMessage());
            return Collections.emptyList();
        }
    }

    private List<RouteStopDto> findRouteSegment(List<RouteStopDto> stops,
                                                String boardId, String boardName,
                                                String exitId, String exitName,
                                                double boardLat, double boardLon,
                                                double exitLat, double exitLon) {
        // Try name/ID match first; fall back to closest stop by coordinates
        int boardIdx = findByNameOrId(stops, boardId, boardName);
        int exitIdx  = findByNameOrId(stops, exitId,  exitName);

        if (boardIdx == -1) boardIdx = closestStopIdx(stops, boardLat, boardLon);
        if (exitIdx  == -1) exitIdx  = closestStopIdx(stops, exitLat,  exitLon);

        log.info("findRouteSegment: board='{}' → idx={} | exit='{}' → idx={} | total={}",
                boardName, boardIdx, exitName, exitIdx, stops.size());
        if (boardIdx == -1 || exitIdx == -1 || boardIdx >= exitIdx) return Collections.emptyList();
        return new ArrayList<>(stops.subList(boardIdx, exitIdx + 1));
    }

    private int findByNameOrId(List<RouteStopDto> stops, String id, String name) {
        for (int i = 0; i < stops.size(); i++) {
            RouteStopDto s = stops.get(i);
            if (matchesStopId(s.id(), id) || matchesStopName(s.name(), name)) return i;
        }
        return -1;
    }

    private int closestStopIdx(List<RouteStopDto> stops, double lat, double lon) {
        int best = -1;
        double bestDist = Double.MAX_VALUE;
        for (int i = 0; i < stops.size(); i++) {
            RouteStopDto s = stops.get(i);
            double d = (s.lat() - lat) * (s.lat() - lat) + (s.lon() - lon) * (s.lon() - lon);
            if (d < bestDist) { bestDist = d; best = i; }
        }
        return best;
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
            List<RouteStopDto> lineStops = getStopsForLine(lineNumber, richting);
            log.info("Line {} direction {}: {} stops", lineNumber, richting, lineStops.size());
            if (!lineStops.isEmpty()) {
                log.info("Returning {} stops for line {}", lineStops.size(), lineNumber);
                return lineStops;
            }
        }

        log.warn("No stops found for line {}", lineNumber);
        return Collections.emptyList();
    }
}
