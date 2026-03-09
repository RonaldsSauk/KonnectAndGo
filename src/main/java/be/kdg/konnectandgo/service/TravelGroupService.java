package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.TransportType;
import be.kdg.konnectandgo.domain.TravelGroup;

import java.util.Map;

public interface TravelGroupService {

    TravelGroup createTravelGroup(Long eventId,TravelGroup group);
    void joinGroup(Long groupId, Long userId);
    void leaveGroup(Long groupId, Long userId);
    Double calculateTripCO2(Long groupId, Double distanceKm);
    Double getAverageGroupSize();
    TransportType getMostPopularTransport();
    Map<String,Integer> getPeakTravelTimes();
}
