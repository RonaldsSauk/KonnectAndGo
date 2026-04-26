package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.controller.api.dto.DeLijnDepartureDto;
import be.kdg.konnectandgo.controller.api.dto.DeLijnStopSummaryDto;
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
import java.util.List;
import java.util.Set;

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
                                               String departureTime, String startingLocation) {
        if (!isSupportedByDeLijn(transportType)) {
            return null;
        }

        double[] destCoords = geocodeAddress(destination);
        if (destCoords == null) return null;

        JsonNode nearestStop = getNearestStop(destCoords[0], destCoords[1]);
        if (nearestStop == null) return null;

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

        double[] originCoords = (startingLocation != null && !startingLocation.isBlank())
                ? geocodeAddress(startingLocation) : null;

        JsonNode originStop = originCoords != null ? getNearestStop(originCoords[0], originCoords[1]) : null;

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

        Set<Integer> directLines = resolveDirectLines(originStop, stopId);
        List<DeLijnDepartureDto> departures = getRealTimeDepartures(realTimeUrl, departureTime, directLines);
        List<String> interruptions = getInterruptions(stopId);

        Double originLat = originCoords != null ? originCoords[0] : null;
        Double originLon = originCoords != null ? originCoords[1] : null;

        return new DeLijnStopSummaryDto(stopName, distance, departures, interruptions,
                stopLat, stopLon, destCoords[0], destCoords[1],
                originLat, originLon, originStopLat, originStopLon, originStopName);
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
        try {
            String raw = deLijnClient.get()
                    .uri("/haltes/indebuurt/{latlng}", lat + "," + lon)
                    .retrieve()
                    .body(String.class);

            JsonNode response = objectMapper.readTree(raw);
            log.info("Nearby stops response: {}", response);

            if (response == null) return null;

            JsonNode haltes = response.path("haltes");
            if (!haltes.isArray() || haltes.isEmpty()) return null;

            return haltes.get(0);
        } catch (Exception e) {
            log.warn("Failed to get nearby stops: {}", e.getMessage());
            return null;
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

    private boolean isSupportedByDeLijn(TransportType type) {
        return type == TransportType.TRAM || type == TransportType.BUS;
    }
}
