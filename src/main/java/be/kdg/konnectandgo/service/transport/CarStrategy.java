package be.kdg.konnectandgo.service.transport;

import be.kdg.konnectandgo.domain.TransportType;
import be.kdg.konnectandgo.domain.TravelGroup;
import org.springframework.stereotype.Component;

@Component
class CarStrategy implements TransportTypeStrategy {

    @Override
    public TransportType supportedType() {
        return TransportType.CAR;
    }

    @Override
    public double co2PerKm() {
        return 0.25;
    }

    @Override
    public void validate(TravelGroup group) {
        Integer seats = group.getAvailableSeats();
        if (seats == null || seats < 1 || seats > 7) {
            throw new IllegalArgumentException(
                    "CAR groups require availableSeats between 1 and 7");
        }
    }
}
