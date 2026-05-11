package be.kdg.konnectandgo.domain;

public enum OccupancyLevel {
    QUIET(1.4), AVERAGE(1.0), PACKED(0.6);

    private final double multiplier;

    OccupancyLevel(double multiplier) {
        this.multiplier = multiplier;
    }

    public double getMultiplier() {
        return multiplier;
    }
}
