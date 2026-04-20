package be.kdg.konnectandgo.controller.api.dto;

import be.kdg.konnectandgo.domain.Message;
import be.kdg.konnectandgo.util.TimeFormatter;

public record MessageDto(
        Long messageId,
        Long senderId,
        String senderFirstName,
        String content,
        String sentAt,
        String messageType,
        Double latitude,
        Double longitude
) {
    public static MessageDto from(Message message) {
        return new MessageDto(
                message.getMessageId(),
                message.getSender().getUserId(),
                message.getSender().getFirstName(),
                message.getContent(),
                TimeFormatter.format(message.getSentAt()),
                message.getMessageType().name(),
                message.getLatitude(),
                message.getLongitude()
        );
    }
}
