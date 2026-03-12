package be.kdg.konnectandgo.controller.api.dto;

import be.kdg.konnectandgo.domain.EventType;

public record EventDto(
        Long eventId,
        EventType eventType,
        String hostedBy,
        String description,
        String address,
        boolean verified
) {
}
