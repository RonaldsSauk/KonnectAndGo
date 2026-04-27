package be.kdg.konnectandgo.service.transport;

import be.kdg.konnectandgo.domain.TransportType;
import be.kdg.konnectandgo.domain.TravelGroup;

public interface TransportTypeStrategy {
    TransportType supportedType();

    double co2PerKm();

    void validate(TravelGroup group);
}
