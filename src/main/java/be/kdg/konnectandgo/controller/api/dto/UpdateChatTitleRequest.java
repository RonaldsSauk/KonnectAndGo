package be.kdg.konnectandgo.controller.api.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateChatTitleRequest(
        @NotBlank String title
) {
}
