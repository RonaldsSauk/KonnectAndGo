package be.kdg.konnectandgo.domain;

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
