package be.kdg.konnectandgo.controller.api.dto;

import jakarta.validation.constraints.NotBlank;

public record ReportChatRequest(
        @NotBlank(message = "Reason is required")
        String reason
) {
}
