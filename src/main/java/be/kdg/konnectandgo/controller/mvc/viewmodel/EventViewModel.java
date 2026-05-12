package be.kdg.konnectandgo.controller.mvc.viewmodel;

import be.kdg.konnectandgo.domain.EventType;
import be.kdg.konnectandgo.domain.Location;

import java.time.LocalDateTime;

public record EventViewModel(
        Long eventId,
        EventType eventType,
        String hostedBy,
        String description,
        Location location,
        boolean verified,
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}
