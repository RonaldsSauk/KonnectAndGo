package be.kdg.konnectandgo.domain;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import be.kdg.konnectandgo.config.EventTypeSerializer;

@JsonSerialize(using = EventTypeSerializer.class)
public enum EventType {
    LECTURE, COUNCIL, PARTY, OTHER;

    public String getEmoji() {
        return switch (this) {
            case LECTURE -> "📚";
            case COUNCIL -> "🏛️";
            case PARTY   -> "🍹";
            case OTHER   -> "✨";
        };
    }
}
