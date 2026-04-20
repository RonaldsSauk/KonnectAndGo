package be.kdg.konnectandgo.controller.api.dto;

import jakarta.validation.constraints.NotNull;

public record StartLiveLocationRequest(
        @NotNull Long chatId,
        @NotNull LiveLocationDuration duration
) {
    public enum LiveLocationDuration {
        FIFTEEN_MINUTES(15),
        ONE_HOUR(60),
        EIGHT_HOURS(480);

        private final int minutes;

        LiveLocationDuration(int minutes) {
            this.minutes = minutes;
        }

        public int getMinutes() {
            return minutes;
        }
    }
}
