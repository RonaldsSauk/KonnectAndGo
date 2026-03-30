package be.kdg.konnectandgo.controller.api.dto;

import java.time.LocalDateTime;

public record createTravelGroupServiceDto(
        Long startEventId,
        Long destEventId,
        String transport,
        Integer availableSeats,
        LocalDateTime departureTime,
        String notes
) {
}
