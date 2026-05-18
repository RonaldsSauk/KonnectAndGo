package be.kdg.konnectandgo.controller.api.dto;

import java.util.List;

public record TransitLegDto(
        String lineNumber,
        String lineDestination,
        String direction,
        RouteStopDto boardStop,
        RouteStopDto alightStop,
        String scheduledDeparture,
        String realTimeDeparture,
        boolean delayed,
        int rideSeconds,
        int stopCount,
        List<RouteStopDto> intermediateStops,
        List<RouteStopDto> lineStops
) {
}
