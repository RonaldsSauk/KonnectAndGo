package be.kdg.konnectandgo.controller.api.dto;

import be.kdg.konnectandgo.domain.EventType;
import be.kdg.konnectandgo.domain.Location;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record NewEventDto(
        @NotNull EventType eventType,
        @NotBlank String hostedBy,
        @NotBlank String description,
        @NotNull Location location,
        @NotNull LocalDateTime startTime,
        @NotNull LocalDateTime endTime
) {
}
