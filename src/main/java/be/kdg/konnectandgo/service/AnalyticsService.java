package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.repository.EventRepository;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import be.kdg.konnectandgo.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Map;

@Service
public class AnalyticsService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final TravelGroupRepository travelGroupRepository;

    public AnalyticsService(UserRepository userRepository, EventRepository eventRepository, TravelGroupRepository travelGroupRepository) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.travelGroupRepository = travelGroupRepository;
    }


    public Integer calculateTotalTrips() {
        return 0;
    }

    public Integer calculateTotalJoinedTrips() {
        return 0;
    }

    public Map<LocalDate, Double> calculateTotalCO2OverTime() {
        return Map.of();
    }
}
