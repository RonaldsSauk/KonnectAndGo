package be.kdg.konnectandgo.controller.api.dto;

public record MessageDto(
        Long messageId,
        Long senderId,
        String senderFirstName,
        String content,
        String sentAt
) {
}
