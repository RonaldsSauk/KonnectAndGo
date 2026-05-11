package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.domain.TransportType;
import be.kdg.konnectandgo.service.EventService;
import be.kdg.konnectandgo.service.TravelGroupService;
import org.springframework.context.MessageSource;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.LocaleResolver;
import jakarta.servlet.http.HttpServletRequest;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Controller
@RequestMapping("/map")
public class MapController {

    private final EventService eventService;
    private final TravelGroupService travelGroupService;
    private final MessageSource messageSource;
    private final LocaleResolver localeResolver;

    public MapController(EventService eventService, TravelGroupService travelGroupService,
                        MessageSource messageSource, LocaleResolver localeResolver) {
        this.eventService = eventService;
        this.travelGroupService = travelGroupService;
        this.messageSource = messageSource;
        this.localeResolver = localeResolver;
    }

    @GetMapping
    public String map(@AuthenticationPrincipal OidcUser oidcUser, Model model) {
        model.addAttribute("events", eventService.getVerifiedEvents());
        model.addAttribute("hostedEvents", java.util.Collections.emptyList());
        if (oidcUser != null) {
            model.addAttribute("firstName", oidcUser.getGivenName());
            String userId = oidcUser.getSubject();
            model.addAttribute("hostedEvents", eventService.getEventsByOwner(userId));
        }
        return "map";
    }


    @GetMapping("/event-direction")
    public String eventDirection(@RequestParam Long eventId, Model model, HttpServletRequest request) {
        var event = eventService.getEventById(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
        var groups = travelGroupService.getFilteredGroups(eventId, null, null);

        Locale locale = localeResolver.resolveLocale(request);
        String seatsAvailableLabel = messageSource.getMessage("direction.seats.available", null, locale);
        Map<Long, String> groupSeatsDisplay = new HashMap<>();
        for (var group : groups) {
            if (TransportType.CAR.equals(group.getTransportType()) && group.getAvailableSeats() != null) {
                int availableSeats = group.getAvailableSeats() - group.getMembers().size();
                groupSeatsDisplay.put(group.getTravelGroupId(),
                        availableSeats + "/" + group.getAvailableSeats() + " " + seatsAvailableLabel);
            }
        }

        model.addAttribute("event", event);
        model.addAttribute("groups", groups);
        model.addAttribute("groupSeatsDisplay", groupSeatsDisplay);
        return "event-direction";
    }

    @GetMapping("/event-transport")
    public String eventTransportOptions(@RequestParam Long eventId, @RequestParam String direction,
                                       Model model, HttpServletRequest request) {
        var event = eventService.getEventById(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));

        Locale locale = localeResolver.resolveLocale(request);
        String directionLabel = "to".equals(direction)
            ? messageSource.getMessage("home.going.to", null, locale)
            : messageSource.getMessage("home.coming.from", null, locale);
        String heading = directionLabel + " " + event.getDescription();

        model.addAttribute("event", event);
        model.addAttribute("direction", direction);
        model.addAttribute("pageHeading", heading);
        return "event-transport";
    }

    @GetMapping("/event-transit")
    public String eventTransitOptions(@RequestParam Long eventId, @RequestParam String direction,
                                     Model model, HttpServletRequest request) {
        var event = eventService.getEventById(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));

        Locale locale = localeResolver.resolveLocale(request);
        String directionLabel = "to".equals(direction)
            ? messageSource.getMessage("home.going.to", null, locale)
            : messageSource.getMessage("home.coming.from", null, locale);
        String heading = directionLabel + " " + event.getDescription();

        model.addAttribute("event", event);
        model.addAttribute("direction", direction);
        model.addAttribute("pageHeading", heading);
        return "event-transit";
    }

    @GetMapping("/transit-route")
    public String transitRoute(@RequestParam Long eventId, @RequestParam String direction, Model model) {
        var event = eventService.getEventById(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
        model.addAttribute("event", event);
        model.addAttribute("direction", direction);
        return "transit-route";
    }

}

