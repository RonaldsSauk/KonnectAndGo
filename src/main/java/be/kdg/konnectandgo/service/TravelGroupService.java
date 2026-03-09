package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.TransportType;
import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.repository.EventRepository;
import be.kdg.konnectandgo.repository.TravelGroupRepository;
import be.kdg.konnectandgo.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class TravelGroupService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final TravelGroupRepository travelGroupRepository;

    public TravelGroupService(UserRepository userRepository, EventRepository eventRepository, TravelGroupRepository travelGroupRepository) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.travelGroupRepository = travelGroupRepository;
    }


    public TravelGroup createTravelGroup(Long eventId, TravelGroup group) {
        return null;
    }

    public void joinGroup(Long groupId, Long userId) {

    }

    public void leaveGroup(Long groupId, Long userId) {

    }

    public Double calculateTripCO2(Long groupId, Double distanceKm) {
        return 0.0;
    }

    public Double getAverageGroupSize() {
        return 0.0;
    }

    public TransportType getMostPopularTransport() {
        return null;
    }

    public Map<String, Integer> getPeakTravelTimes() {
        return Map.of();
    }
}
