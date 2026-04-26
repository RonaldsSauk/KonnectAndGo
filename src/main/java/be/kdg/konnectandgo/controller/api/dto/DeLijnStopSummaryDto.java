package be.kdg.konnectandgo.controller.api.dto;

import java.util.List;

public record DeLijnStopSummaryDto(
        String stopName,
        int distanceMeters,
        List<DeLijnDepartureDto> nextDepartures,
        List<String> interruptions
) {
}
