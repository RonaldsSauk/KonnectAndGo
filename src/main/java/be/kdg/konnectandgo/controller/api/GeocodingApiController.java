package be.kdg.konnectandgo.controller.api;

import be.kdg.konnectandgo.controller.api.dto.GeocodeResponse;
import be.kdg.konnectandgo.service.GeocodingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/geocode")
public class GeocodingApiController {

    private final GeocodingService geocodingService;

    public GeocodingApiController(GeocodingService geocodingService) {
        this.geocodingService = geocodingService;
    }

    @GetMapping
    public GeocodeResponse geocode(@RequestParam String address) {
        return geocodingService.geocode(address)
                .map(loc -> GeocodeResponse.ok(loc.getAddress(), loc.getLatitude(), loc.getLongitude()))
                .orElseGet(() -> GeocodeResponse.invalid("Address could not be resolved"));
    }
}
