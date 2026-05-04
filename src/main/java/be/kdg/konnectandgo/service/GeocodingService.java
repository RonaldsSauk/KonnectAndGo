package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.Location;

import java.util.Optional;

public interface GeocodingService {
    Optional<Location> geocode(String address);
}
