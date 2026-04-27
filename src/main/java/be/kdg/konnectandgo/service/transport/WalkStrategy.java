package be.kdg.konnectandgo.service.transport;

import be.kdg.konnectandgo.domain.TransportType;
import org.springframework.stereotype.Component;

@Component
class WalkStrategy extends NoSeatsStrategy {

    @Override
    public TransportType supportedType() {
        return TransportType.WALK;
    }

    @Override
    public double co2PerKm() {
        return 0.0;
    }
}
