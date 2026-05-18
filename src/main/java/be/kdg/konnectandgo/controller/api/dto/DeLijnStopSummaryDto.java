package be.kdg.konnectandgo.controller.api.dto;

import java.util.List;

public record DeLijnStopSummaryDto(
        List<ItineraryDto> options,
        List<String> interruptions,
        double originLat,
        double originLon,
        double destLat,
        double destLon,
        String destName,
        String originName
) {
}
