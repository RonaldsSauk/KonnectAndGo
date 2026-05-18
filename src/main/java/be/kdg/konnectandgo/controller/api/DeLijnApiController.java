package be.kdg.konnectandgo.controller.api;

import be.kdg.konnectandgo.controller.api.dto.DeLijnStopSummaryDto;
import be.kdg.konnectandgo.controller.api.dto.RouteStopDto;
import be.kdg.konnectandgo.domain.TransportType;
import be.kdg.konnectandgo.service.DeLijnService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/delijn")
public class DeLijnApiController {

    private static final Logger log = LoggerFactory.getLogger(DeLijnApiController.class);

    private final DeLijnService deLijnService;

    public DeLijnApiController(DeLijnService deLijnService) {
        this.deLijnService = deLijnService;
    }

    @GetMapping("/summary")
    public ResponseEntity<DeLijnStopSummaryDto> getSummary(
            @RequestParam(required = false) String destination,
            @RequestParam String transport,
            @RequestParam(required = false) String departureTime,
            @RequestParam(required = false) String startingLocation,
            @RequestParam(required = false) Double startLat,
            @RequestParam(required = false) Double startLon,
            @RequestParam(required = false) Double destLat,
            @RequestParam(required = false) Double destLon) {

        log.info("De Lijn summary: start='{}'({},{}) dest='{}'({},{}) transport='{}' time='{}'",
                startingLocation, startLat, startLon, destination, destLat, destLon, transport, departureTime);

        TransportType transportType;
        try {
            transportType = TransportType.valueOf(transport.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }

        if ((destination == null || destination.isBlank()) && (destLat == null || destLon == null)) {
            return ResponseEntity.badRequest().build();
        }

        DeLijnStopSummaryDto summary = deLijnService.getStopSummary(
                destination, transportType, departureTime,
                startingLocation, startLat, startLon, destLat, destLon);

        if (summary == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/line-stops")
    public ResponseEntity<List<RouteStopDto>> getLineStops(@RequestParam String lineNumber) {
        log.info("De Lijn line stops requested: lineNumber={}", lineNumber);
        try {
            int lineNum = Integer.parseInt(lineNumber);
            List<RouteStopDto> stops = deLijnService.getStopsForLinePublic(lineNum);
            return ResponseEntity.ok(stops);
        } catch (NumberFormatException e) {
            log.error("Invalid line number: {}", lineNumber);
            return ResponseEntity.badRequest().build();
        }
    }
}
