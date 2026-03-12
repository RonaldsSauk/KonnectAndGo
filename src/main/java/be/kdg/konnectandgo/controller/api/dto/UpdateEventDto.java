package be.kdg.konnectandgo.controller.api.dto;

import be.kdg.konnectandgo.domain.EventType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateEventDto(
        @NotNull EventType eventType,
        @NotBlank String hostedBy,
        @NotBlank String description,
        @NotBlank String address
) {
}
