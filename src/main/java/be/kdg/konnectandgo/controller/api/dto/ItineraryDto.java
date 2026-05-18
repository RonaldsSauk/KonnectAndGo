package be.kdg.konnectandgo.controller.api.dto;

import java.util.List;

public record ItineraryDto(
        int totalSeconds,
        int waitSeconds,
        WalkLegDto walkToStop,
        List<TransitLegDto> transit,
        WalkLegDto walkFromStop
) {
}
