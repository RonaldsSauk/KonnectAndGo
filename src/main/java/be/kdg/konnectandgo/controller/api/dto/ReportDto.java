package be.kdg.konnectandgo.controller.api.dto;

import be.kdg.konnectandgo.domain.ReportStatus;

public record ReportDto(
        Long reportId,
        String description,
        ReportStatus status,
        Long reportedById,
        Long reportedUserId,
        Long messageId
) {
}
