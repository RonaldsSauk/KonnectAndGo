package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.Location;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class NominatimGeocodingService implements GeocodingService {

    private static final Logger log = LoggerFactory.getLogger(NominatimGeocodingService.class);

    private static final String NOMINATIM_URL = "https://nominatim.openstreetmap.org/search";

    @Override
    public Optional<Location> geocode(String address) {
        if (address == null || address.trim().isEmpty()) {
            return Optional.empty();
        }

        try {
            String query = address.trim();

            // Add Antwerp context if not already there
            if (!query.toLowerCase().contains("antwerp") &&
                !query.toLowerCase().contains("antwerpen") &&
                !query.toLowerCase().contains("belgium") &&
                !query.toLowerCase().contains("belgië")) {
                query = query + ", Antwerp, Belgium";
            }

            String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
            String urlString = NOMINATIM_URL + "?q=" + encodedQuery + "&format=json&limit=1&countrycodes=be";

            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) URI.create(urlString).toURL().openConnection();
            conn.setRequestProperty("User-Agent", "KonnectAndGo/1.0");
            conn.setRequestProperty("Accept", "application/json");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() != 200) {
                log.warn("Nominatim API error: {}", conn.getResponseCode());
                return Optional.empty();
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            conn.disconnect();

            String json = response.toString();

            // Parse JSON manually to avoid dependency issues
            if (json.contains("\"lat\"")) {
                try {
                    // Extract latitude
                    Pattern latPattern = Pattern.compile("\"lat\":\"([^\"]+)\"");
                    Matcher latMatcher = latPattern.matcher(json);
                    if (!latMatcher.find()) {
                        return Optional.empty();
                    }
                    double lat = Double.parseDouble(latMatcher.group(1));

                    // Extract longitude
                    Pattern lonPattern = Pattern.compile("\"lon\":\"([^\"]+)\"");
                    Matcher lonMatcher = lonPattern.matcher(json);
                    if (!lonMatcher.find()) {
                        return Optional.empty();
                    }
                    double lon = Double.parseDouble(lonMatcher.group(1));

                    // Use the original user input as the address (already in clean format)
                    String cleanAddress = address.trim();

                    return Optional.of(new Location(cleanAddress, lat, lon));
                } catch (Exception e) {
                    log.warn("Error parsing Nominatim response: {}", e.getMessage());
                    return Optional.empty();
                }
            }

            return Optional.empty();

        } catch (Exception e) {
            log.error("Geocoding error for address '{}': {}", address, e.getMessage());
            return Optional.empty();
        }
    }
}
