package be.kdg.konnectandgo.controller.api.dto;

public record ChatUnreadCountDto(
        Long groupChatId,
        int unreadCount
) {
}
