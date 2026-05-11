package be.kdg.konnectandgo.domain;

public enum VehicleType {
    PETROL_DIESEL(0.21), HYBRID(0.12), ELECTRIC(0.05);

    private final double co2PerKm;

    VehicleType(double co2PerKm) {
        this.co2PerKm = co2PerKm;
    }

    public double getCo2PerKm() {
        return co2PerKm;
    }
}
