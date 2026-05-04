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

        // Geocode destination and get nearest stop name
        double[] destCoords = geocodeAddress(destination);
        if (destCoords == null) return null;

        // Get origin coordinates
        double[] originCoords;
        if (startLat != null && startLon != null) {
            originCoords = new double[]{startLat, startLon};
        } else {
            originCoords = (startingLocation != null && !startingLocation.isBlank())
                    ? geocodeAddress(startingLocation) : null;
        }
        if (originCoords == null) return null;

        log.info("========== DELIJN DEPARTURE SUMMARY ==========");
        log.info("Origin: {},{}", originCoords[0], originCoords[1]);
        log.info("Destination: {},{}", destCoords[0], destCoords[1]);
        log.info("Transport: {}", transportType);

        // Extract city name from destination (last part after comma)
        String targetCity = extractCity(destination);
        log.info("Target city: {}", targetCity);

        try {
            // Find nearby stops and select one matching transport type
            List<JsonNode> nearbyStops = getNearestStops(originCoords[0], originCoords[1], 10);
            if (nearbyStops.isEmpty()) {
                log.warn("No nearby stops found at origin");
                return null;
            }

            // Find first stop that has the requested transport type
            JsonNode originStop = null;
            String originStopId = null;
            String originStopName = null;

            for (JsonNode stop : nearbyStops) {
                String stopId = stop.path("id").asText();
                String stopName = stop.path("naam").asText();
                if (stopId.isEmpty()) continue;

                // Filter by city if specified
                if (targetCity != null && !stopName.toLowerCase().contains(targetCity.toLowerCase())) {
                    log.debug("Skipping stop {} (not in {})", stopName, targetCity);
                    continue;
                }

                // Get lines for this stop
                Set<Integer> lineNumbers = getLinesForStop(stopId);
                boolean hasBus = lineNumbers.stream().anyMatch(n -> n > 200 || (n >= 100 && n < 200));
                boolean hasTram = lineNumbers.stream().anyMatch(n -> n < 100);

                log.info("Stop: {} (id={}) has bus={} tram={} lines={}", stopName, stopId, hasBus, hasTram, lineNumbers);

                // Match transport type
                boolean matches = (transportType == TransportType.TRAM && hasTram) ||
                        (transportType == TransportType.BUS && hasBus);

                if (matches) {
                    originStop = stop;
                    originStopId = stopId;
                    originStopName = stopName;
                    log.info("Selected stop for {}: {} (id={})", transportType, originStopName, originStopId);
                    break;
                }
            }

            if (originStopId == null) {
                log.warn("No nearby stops found matching transport type: {}", transportType);
                return null;
            }

            // Get nearest stop to destination
            JsonNode destStop = getNearestStop(destCoords[0], destCoords[1]);
            String destStopName = (destStop != null) ? destStop.path("naam").asText() : "Destination";
            log.info("Destination stop: {}", destStopName);

            // Get real-time departures from origin stop
            String realTimePath = "/haltes/1/" + originStopId + "/real-time";
            List<DeLijnDepartureDto> allDepartures = getRealTimeDepartures(realTimePath, departureTime, null);

            // Filter departures by transport type
            List<DeLijnDepartureDto> departures = new ArrayList<>();
            for (DeLijnDepartureDto d : allDepartures) {
                try {
                    int lineNum = Integer.parseInt(d.lineNumber());
                    boolean isTram = lineNum < 100;
                    boolean isBus = lineNum >= 100;

                    boolean matches = (transportType == TransportType.TRAM && isTram) ||
                            (transportType == TransportType.BUS && isBus);

                    if (matches) {
                        departures.add(d);
                    }
                } catch (NumberFormatException e) {
                    log.debug("Could not parse line number: {}", d.lineNumber());
                }
            }

            log.info("All departures from {}: {} (filtered to {} for {})", originStopId, allDepartures.size(), departures.size(), transportType);
            for (DeLijnDepartureDto d : departures) {
                log.info("  Line {} → {} at {}", d.lineNumber(), d.destination(), d.scheduledTime());
            }
            log.info("==============================================");

            return new DeLijnStopSummaryDto(
                destStopName,
                0,
                departures,
                Collections.emptyList(),
                destCoords[0], destCoords[1],
                destCoords[0], destCoords[1],
                originCoords[0], originCoords[1],
                originCoords[0], originCoords[1],
                originStopName,
                null,
                null
            );

        } catch (Exception e) {
            log.error("Error getting departure summary: {}", e.getMessage(), e);
            return null;
        }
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

            if (result != null && result.isArray() && !result.isEmpty()) {
                double lat = result.get(0).path("lat").asDouble();
                double lon = result.get(0).path("lon").asDouble();
                log.info("Geocoded '{}' → lat={}, lon={}", address, lat, lon);
                return new double[]{lat, lon};
            }

            // Fallback: try with just the last part (e.g., just "Antwerp" if input was "KdG Humaniora, Antwerp")
            log.warn("Nominatim returned no results for '{}', trying fallback...", address);
            String[] parts = address.split(",");
            if (parts.length > 1) {
                String fallbackAddress = parts[parts.length - 1].trim();
                log.info("Fallback geocoding with: {}", fallbackAddress);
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

            log.warn("All geocoding attempts failed for: {}", address);
            return null;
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

    private List<DeLijnDepartureDto> getRealTimeDepartures(String realTimePath, String departureTime, Set<Integer> destLines) {
        log.info("getRealTimeDepartures called: realTimePath={}, destLines={}", realTimePath, destLines);

        if (realTimePath == null) {
            log.warn("realTimePath is null, returning empty");
            return Collections.emptyList();
        }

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

            if (response == null) {
                log.warn("Response is null");
                return Collections.emptyList();
            }

            List<DeLijnDepartureDto> departures = new ArrayList<>();
            JsonNode halteDoorkomsten = response.path("halteDoorkomsten");
            if (!halteDoorkomsten.isArray() || halteDoorkomsten.isEmpty()) {
                log.warn("No halteDoorkomsten in response");
                return Collections.emptyList();
            }

            JsonNode doorkomsten = halteDoorkomsten.get(0).path("doorkomsten");
            if (!doorkomsten.isArray()) {
                log.warn("No doorkomsten array");
                return Collections.emptyList();
            }

            log.info("Found {} total doorkomsten", doorkomsten.size());

            for (JsonNode d : doorkomsten) {
                if (departures.size() >= 2) break;
                String status = d.path("status").asText("");
                if ("CANCELLED".equals(status)) {
                    log.debug("Skipping cancelled departure");
                    continue;
                }

                int lineNumberInt = d.path("lijnnummer").asInt();

                // Only filter by destLines if they're provided (non-null and non-empty)
                if (destLines != null && !destLines.isEmpty()) {
                    log.debug("Checking line {}: in destLines? {}", lineNumberInt, destLines.contains(lineNumberInt));
                    if (!destLines.contains(lineNumberInt)) {
                        log.debug("Line {} not in destination lines, skipping", lineNumberInt);
                        continue;
                    }
                }

                String scheduled = d.path("dienstregelingTijdstip").asText(null);

                if (targetTime != null && scheduled != null) {
                    try {
                        java.time.LocalTime busTime = java.time.LocalDateTime.parse(scheduled).toLocalTime();
                        if (busTime.isBefore(targetTime.minusMinutes(10))) continue;
                    } catch (Exception ignored) {}
                }

                String lineNumber = String.valueOf(lineNumberInt);
                String dest = d.path("bestemming").asText(null);
                String realTime = d.path("real-timeTijdstip").asText(scheduled);
                boolean delayed = realTime != null && scheduled != null && !realTime.equals(scheduled);
                departures.add(new DeLijnDepartureDto(lineNumber, dest, scheduled, realTime, delayed, true));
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

    private String extractCity(String address) {
        if (address == null || address.isBlank()) return null;
        String[] parts = address.split(",");
        if (parts.length > 1) {
            return parts[parts.length - 1].trim();
        }
        return null;
    }
}
