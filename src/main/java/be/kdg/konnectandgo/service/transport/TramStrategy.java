package be.kdg.konnectandgo.service.transport;

import be.kdg.konnectandgo.domain.TransportType;
import org.springframework.stereotype.Component;

@Component
class TramStrategy extends NoSeatsStrategy {

    @Override
    public TransportType supportedType() {
        return TransportType.TRAM;
    }

    @Override
    public double co2PerKm() {
        return 0.06;
    }
}
