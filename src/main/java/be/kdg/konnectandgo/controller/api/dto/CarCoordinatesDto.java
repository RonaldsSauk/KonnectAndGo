package be.kdg.konnectandgo.controller.api.dto;

public record CarCoordinatesDto(
        double startLat,
        double startLon,
        double endLat,
        double endLon
) {
}
