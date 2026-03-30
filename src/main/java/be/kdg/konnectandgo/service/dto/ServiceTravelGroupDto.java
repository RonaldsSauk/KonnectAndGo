package be.kdg.konnectandgo.service.dto;

import be.kdg.konnectandgo.domain.TransportType;

import java.time.LocalDateTime;

public record ServiceTravelGroupDto(
        Long startEventId,
        Long destEventId,
        TransportType transport,
        Integer availableSeats,
        LocalDateTime departureTime,
        String notes
){
}
