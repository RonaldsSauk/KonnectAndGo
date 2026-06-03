package be.kdg.konnectandgo.domain;

public enum TransportType {
    TRAM, BUS, CAR, BICYCLE, WALK, TRAIN;

    public String emoji() {
        return switch (this) {
            case CAR -> "🚗";
            case BUS -> "🚌";
            case BICYCLE -> "🚲";
            case WALK -> "🚶";
            case TRAIN -> "🚇";
            case TRAM -> "🚊";
        };
    }
}
