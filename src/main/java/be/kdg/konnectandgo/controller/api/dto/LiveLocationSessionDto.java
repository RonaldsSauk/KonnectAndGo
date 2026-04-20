package be.kdg.konnectandgo.controller.api.dto;

import be.kdg.konnectandgo.domain.LiveLocationSession;

public record LiveLocationSessionDto(
        Long sessionId,
        Long chatId,
        Long userId,
        String senderFirstName,
        Double latitude,
        Double longitude,
        String startTime,
        String endTime
) {
    public static LiveLocationSessionDto from(LiveLocationSession session) {
        return new LiveLocationSessionDto(
                session.getId(),
                session.getGroupChat().getGroupChatId(),
                session.getUser().getUserId(),
                session.getUser().getFirstName(),
                session.getLastLat(),
                session.getLastLng(),
                session.getStartTime().toString(),
                session.getEndTime().toString()
        );
    }
}
