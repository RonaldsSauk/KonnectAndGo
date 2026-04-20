package be.kdg.konnectandgo.controller.api.dto;

public record LiveLocationEventDto(
        String eventType,
        Long sessionId,
        Long chatId,
        Long userId,
        String senderFirstName,
        Double latitude,
        Double longitude,
        String startTime,
        String endTime
) {
    public static final String EVENT_START = "LIVE_LOCATION_START";
    public static final String EVENT_UPDATE = "LIVE_LOCATION_UPDATE";
    public static final String EVENT_STOP = "LIVE_LOCATION_STOP";
}
