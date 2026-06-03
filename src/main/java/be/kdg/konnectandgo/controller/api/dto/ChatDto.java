package be.kdg.konnectandgo.controller.api.dto;

import java.time.LocalDateTime;

public record ChatDto(
        Long groupChatId,
        String title,
        boolean isDirect,
        LocalDateTime lastMessageTime
) {
}
