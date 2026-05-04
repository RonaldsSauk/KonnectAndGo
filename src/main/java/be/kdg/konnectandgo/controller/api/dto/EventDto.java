package be.kdg.konnectandgo.controller.api.dto;

import be.kdg.konnectandgo.domain.EventType;
import be.kdg.konnectandgo.domain.Location;

public record EventDto(
        Long eventId,
        EventType eventType,
        String hostedBy,
        String description,
        Location location,
        boolean verified
) {
}
