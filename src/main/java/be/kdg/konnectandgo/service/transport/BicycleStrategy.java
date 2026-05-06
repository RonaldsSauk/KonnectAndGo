package be.kdg.konnectandgo.service.transport;

import be.kdg.konnectandgo.domain.TransportType;
import org.springframework.stereotype.Component;

@Component
class BicycleStrategy extends NoSeatsStrategy {

    @Override
    public TransportType supportedType() {
        return TransportType.BICYCLE;
    }

    @Override
    public double co2PerKm() {
        return 0.0;
    }
}
