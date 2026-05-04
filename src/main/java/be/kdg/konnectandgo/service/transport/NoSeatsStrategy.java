package be.kdg.konnectandgo.service.transport;

import be.kdg.konnectandgo.domain.TravelGroup;

abstract class NoSeatsStrategy implements TransportTypeStrategy {

    @Override
    public void validate(TravelGroup group) {
        if (group.getAvailableSeats() != null) {
            throw new IllegalArgumentException(
                    supportedType() + " groups must not specify availableSeats");
        }
    }
}
