package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.service.EventService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/map")
public class MapController {

    private final EventService eventService;

    public MapController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public String map(@AuthenticationPrincipal OidcUser oidcUser, Model model) {
        model.addAttribute("events", eventService.getVerifiedEvents());
        if (oidcUser != null) {
            model.addAttribute("firstName", oidcUser.getGivenName());
        }
        return "map";
    }


    @GetMapping("/event-direction")
    public String eventDirection(@RequestParam Long eventId, Model model) {
        var event = eventService.getEventById(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
        model.addAttribute("event", event);
        return "event-direction";
    }

    @GetMapping("/event-transport")
    public String eventTransportOptions(@RequestParam Long eventId, @RequestParam String direction, Model model) {
        var event = eventService.getEventById(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
        model.addAttribute("event", event);
        model.addAttribute("direction", direction);
        return "event-transport";
    }
}

