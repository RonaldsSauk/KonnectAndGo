package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.TransportType;

import java.util.Optional;

public interface RoutingService {
    Optional<Double> getRouteDistanceKm(double lat1, double lon1, double lat2, double lon2, TransportType transportType);
}
