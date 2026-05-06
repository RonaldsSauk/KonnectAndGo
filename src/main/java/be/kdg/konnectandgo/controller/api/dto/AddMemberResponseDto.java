package be.kdg.konnectandgo.controller.api.dto;

public record AddMemberResponseDto(
        Long newGroupChatId,
        boolean groupChatCreated
) {
}
