package be.kdg.konnectandgo.controller.api.dto;

public record ChatDto(
    Long groupChatId,
    String title,
    boolean isDirect
) {}
