package be.kdg.konnectandgo.controller.api.dto;

import jakarta.validation.constraints.NotBlank;

public record ReportMessageRequest(
        @NotBlank(message = "Description is required")
        String description,
        Long messageId
) {
}
