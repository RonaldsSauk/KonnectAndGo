package be.kdg.konnectandgo.controller.api.dto;

import jakarta.validation.constraints.NotNull;

public record AddMemberRequest(
        @NotNull Long userId
) {
}
