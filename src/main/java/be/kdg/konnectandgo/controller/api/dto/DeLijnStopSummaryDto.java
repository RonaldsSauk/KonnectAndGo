package be.kdg.konnectandgo.controller.api.dto;

import java.util.List;

public record DeLijnStopSummaryDto(
        String stopName,
        int distanceMeters,
        List<DeLijnDepartureDto> nextDepartures,
        List<String> interruptions,
        double stopLat,
        double stopLon,
        double destLat,
        double destLon,
        Double originLat,
        Double originLon,
        Double originStopLat,
        Double originStopLon,
        String originStopName,
        List<RouteStopDto> primaryRouteStops,
        List<RouteStopDto> secondaryRouteStops
) {
}
