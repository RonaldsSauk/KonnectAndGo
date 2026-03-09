package be.kdg.konnectandgo.service;

import java.time.LocalDate;
import java.util.Map;

public interface AnalyticsService {

    Integer calculateTotalTrips();
    Integer calculateTotalJoinedTrips();
    Map<LocalDate, Double> calculateTotalCO2OverTime();
}
