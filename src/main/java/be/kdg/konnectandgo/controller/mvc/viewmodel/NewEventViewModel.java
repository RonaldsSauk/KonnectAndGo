package be.kdg.konnectandgo.controller.mvc.viewmodel;

import be.kdg.konnectandgo.domain.EventType;
import be.kdg.konnectandgo.domain.Location;

public record NewEventViewModel(
        EventType eventType,
        String hostedBy,
        String description,
        Location location,
        boolean verified
) {
}
