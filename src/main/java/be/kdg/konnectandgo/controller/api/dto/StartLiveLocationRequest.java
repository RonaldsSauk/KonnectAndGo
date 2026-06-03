package be.kdg.konnectandgo.controller.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

public record StartLiveLocationRequest(
        @NotNull Long chatId,
        @NotNull LiveLocationDuration duration
) {
    @Getter
    public enum LiveLocationDuration {
        FIFTEEN_MINUTES(15),
        ONE_HOUR(60),
        EIGHT_HOURS(480);

        private final int minutes;

        LiveLocationDuration(int minutes) {
            this.minutes = minutes;
        }

    }
}
