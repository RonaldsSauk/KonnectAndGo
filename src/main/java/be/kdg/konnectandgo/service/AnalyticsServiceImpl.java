package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.repository.EventRepository;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import be.kdg.konnectandgo.repository.UserRepository;

import java.time.LocalDate;
import java.util.Map;

public class AnalyticsServiceImpl implements AnalyticsService{

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final TravelGroupRepository travelGroupRepository;

    public AnalyticsServiceImpl(UserRepository userRepository, EventRepository eventRepository, TravelGroupRepository travelGroupRepository) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.travelGroupRepository = travelGroupRepository;
    }


    @Override
    public Integer calculateTotalTrips() {
        return 0;
    }

    @Override
    public Integer calculateTotalJoinedTrips() {
        return 0;
    }

    @Override
    public Map<LocalDate, Double> calculateTotalCO2OverTime() {
        return Map.of();
    }
}
