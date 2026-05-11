package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.TransportType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class OsrmRoutingService implements RoutingService {

    private static final Logger log = LoggerFactory.getLogger(OsrmRoutingService.class);

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String osrmBaseUrl;

    public OsrmRoutingService(RestTemplate restTemplate, ObjectMapper objectMapper,
                              @Value("${osrm.base-url:https://router.project-osrm.org}") String osrmBaseUrl) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.osrmBaseUrl = osrmBaseUrl;
    }

    @Override
    public Optional<Double> getRouteDistanceKm(double lat1, double lon1, double lat2, double lon2, TransportType transportType) {
        String profile = osrmProfile(transportType);
        String url = osrmBaseUrl + "/route/v1/" + profile + "/" + lon1 + "," + lat1 + ";" + lon2 + "," + lat2 + "?overview=false";

        try {
            String response = restTemplate.getForObject(url, String.class);
            if (response == null) {
                return Optional.empty();
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> map = objectMapper.readValue(response, Map.class);

            if (!"Ok".equals(map.get("code"))) {
                return Optional.empty();
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> routes = (List<Map<String, Object>>) map.get("routes");
            if (routes == null || routes.isEmpty()) {
                return Optional.empty();
            }

            Map<String, Object> route = routes.get(0);
            Number distance = (Number) route.get("distance");
            if (distance == null) {
                return Optional.empty();
            }

            return Optional.of(distance.doubleValue() / 1000.0);
        } catch (Exception e) {
            log.warn("OSRM routing failed for {} → {} ({}): {}", lat1, lat2, transportType, e.getMessage());
            return Optional.empty();
        }
    }

    private String osrmProfile(TransportType transport) {
        return switch (transport) {
            case WALK -> "foot";
            case BICYCLE -> "bike";
            default -> "driving";
        };
    }
}
