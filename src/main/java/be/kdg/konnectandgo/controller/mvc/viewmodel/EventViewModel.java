package be.kdg.konnectandgo.controller.mvc.viewmodel;

import be.kdg.konnectandgo.domain.EventType;

public record EventViewModel(
        Long eventId,
        EventType eventType,
        String hostedBy,
        String description,
        String address,
        boolean verified
) {
}
