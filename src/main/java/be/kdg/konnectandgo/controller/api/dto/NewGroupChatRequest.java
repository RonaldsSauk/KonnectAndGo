package be.kdg.konnectandgo.controller.api.dto;

import jakarta.validation.constraints.NotBlank;

public record NewGroupChatRequest(
        @NotBlank String title
) {
}
