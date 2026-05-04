package be.kdg.konnectandgo.controller.api.dto;

import be.kdg.konnectandgo.domain.TransportType;

import java.time.LocalDateTime;

public record CreateGroupRequest(
        Long startEventId,
        String startAddress,
        Double startLatitude,
        Double startLongitude,
        Long destEventId,
        String destAddress,
        Double destLatitude,
        Double destLongitude,
        TransportType transport,
        Integer availableSeats,
        LocalDateTime departureTime,
        String notes
) {
}
