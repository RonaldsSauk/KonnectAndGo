package be.kdg.konnectandgo.domain;

public enum TransportType {
    TRAM, BUS, CAR, BICYCLE, WALK;

    public String emoji() {
        return switch (this) {
            case CAR -> "🚗";
            case BUS -> "🚌";
            case BICYCLE -> "🚲";
            case WALK -> "🚶";
            case TRAM -> "🚊";
        };
    }
}
