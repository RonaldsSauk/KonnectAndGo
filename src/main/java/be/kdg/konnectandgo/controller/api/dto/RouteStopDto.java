package be.kdg.konnectandgo.controller.api.dto;

public record RouteStopDto(
        String id,
        String name,
        double lat,
        double lon
) {
}
