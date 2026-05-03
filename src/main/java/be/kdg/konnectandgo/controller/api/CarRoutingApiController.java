package be.kdg.konnectandgo.controller.api;

import be.kdg.konnectandgo.controller.api.dto.CarCoordinatesDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/api/routing")
public class CarRoutingApiController {

    private static final Logger log = LoggerFactory.getLogger(CarRoutingApiController.class);

    private final RestClient nominatimClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public CarRoutingApiController() {
        this.nominatimClient = RestClient.builder()
                .baseUrl("https://nominatim.openstreetmap.org")
                .defaultHeader("User-Agent", "KonnectAndGo/1.0")
                .build();
    }

    @GetMapping("/coordinates")
    public ResponseEntity<CarCoordinatesDto> getCoordinates(
            @RequestParam String startingLocation,
            @RequestParam String destination,
            @RequestParam(required = false) Double startLat,
            @RequestParam(required = false) Double startLon) {

        log.info("Geocoding car route: '{}' → '{}'", startingLocation, destination);

        double[] start;
        if (startLat != null && startLon != null) {
            start = new double[]{startLat, startLon};
            log.info("Using provided coordinates for start: lat={}, lon={}", startLat, startLon);
        } else {
            start = geocode(startingLocation);
        }
        double[] end = geocode(destination);

        if (start == null || end == null) {
            log.warn("Geocoding failed for '{}' or '{}'", startingLocation, destination);
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(new CarCoordinatesDto(start[0], start[1], end[0], end[1]));
    }

    private double[] geocode(String address) {
        try {
            String raw = nominatimClient.get()
                    .uri("/search?q={q}&format=json&limit=1&countrycodes=be", address + ", Belgium")
                    .retrieve()
                    .body(String.class);

            JsonNode result = objectMapper.readTree(raw);
            if (result == null || !result.isArray() || result.isEmpty()) return null;

            double lat = result.get(0).path("lat").asDouble();
            double lon = result.get(0).path("lon").asDouble();
            log.info("Geocoded '{}' → lat={}, lon={}", address, lat, lon);
            return new double[]{lat, lon};
        } catch (Exception e) {
            log.warn("Geocoding failed for '{}': {}", address, e.getMessage());
            return null;
        }
    }
}
