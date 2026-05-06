package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.Location;
import org.springframework.stereotype.Service;

import java.util.Optional;

//@Service
public class StubGeocodingService implements GeocodingService {

    @Override
    public Optional<Location> geocode(String address) {
        if (address == null) return Optional.empty();
        String trimmed = address.trim();
        if (trimmed.length() < 5) return Optional.empty();

        boolean hasLetter = trimmed.chars().anyMatch(Character::isLetter);
        boolean hasDigit = trimmed.chars().anyMatch(Character::isDigit);
        if (!hasLetter || !hasDigit) return Optional.empty();

        double lat = 51.2194 + (Math.abs(trimmed.hashCode() % 1000) / 100000.0);
        double lng = 4.4025 + (Math.abs((trimmed.hashCode() >> 10) % 1000) / 100000.0);
        return Optional.of(new Location(trimmed, lat, lng));
    }
}
