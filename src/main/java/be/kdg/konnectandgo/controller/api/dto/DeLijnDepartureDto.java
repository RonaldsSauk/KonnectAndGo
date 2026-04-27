package be.kdg.konnectandgo.controller.api.dto;

public record DeLijnDepartureDto(
        String lineNumber,
        String destination,
        String scheduledTime,
        String realTime,
        boolean delayed,
        boolean direct
) {
}
