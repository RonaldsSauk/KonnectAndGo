package be.kdg.konnectandgo.controller.api.dto;

import be.kdg.konnectandgo.domain.TransportType;

import java.time.LocalDateTime;

public record CreateGroupRequest(
        Long startEventId,
        Long destEventId,
        TransportType transport,
        Integer availableSeats,
        LocalDateTime departureTime,
        String notes
) {
}
