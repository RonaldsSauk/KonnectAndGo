package be.kdg.konnectandgo.service.transport;

import be.kdg.konnectandgo.domain.TransportType;
import org.springframework.stereotype.Component;

@Component
class TrainStrategy extends NoSeatsStrategy {

    @Override
    public TransportType supportedType() {
        return TransportType.TRAIN;
    }

    @Override
    public double co2PerKm() {
        return 0.05;
    }
}
