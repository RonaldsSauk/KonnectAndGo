package be.kdg.konnectandgo.controller.api.dto;

public record WalkLegDto(
        int distanceMeters,
        int durationSeconds,
        RouteStopDto stop
) {
}
