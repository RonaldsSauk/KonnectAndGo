package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.TransportType;
import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.repository.EventRepository;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import be.kdg.konnectandgo.repository.UserRepository;

import java.util.Map;

public class TravelGroupServiceImpl implements TravelGroupService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final TravelGroupRepository travelGroupRepository;

    public TravelGroupServiceImpl(UserRepository userRepository, EventRepository eventRepository, TravelGroupRepository travelGroupRepository) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.travelGroupRepository = travelGroupRepository;
    }


    @Override
    public TravelGroup createTravelGroup(Long eventId, TravelGroup group) {
        return null;
    }

    @Override
    public void joinGroup(Long groupId, Long userId) {

    }

    @Override
    public void leaveGroup(Long groupId, Long userId) {

    }

    @Override
    public Double calculateTripCO2(Long groupId, Double distanceKm) {
        return 0.0;
    }

    @Override
    public Double getAverageGroupSize() {
        return 0.0;
    }

    @Override
    public TransportType getMostPopularTransport() {
        return null;
    }

    @Override
    public Map<String, Integer> getPeakTravelTimes() {
        return Map.of();
    }
}
