package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.service.EventService;
import be.kdg.konnectandgo.service.TravelGroupService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final EventService eventService;
    private final TravelGroupService travelGroupService;

    public HomeController(EventService eventService, TravelGroupService travelGroupService) {
        this.eventService = eventService;
        this.travelGroupService = travelGroupService;
    }

    @GetMapping("/")
    public String home(@AuthenticationPrincipal OidcUser oidcUser) {
        if (oidcUser == null) {
            return "redirect:/login";
        }
        return "redirect:/map";
    }

    @GetMapping("/home")
    @Transactional
    public String events(@AuthenticationPrincipal OidcUser oidcUser, Model model) {
        if (oidcUser == null) {
            return "redirect:/login";
        }
        var events = eventService.getVerifiedEvents();
        model.addAttribute("events", events);
        model.addAttribute("groups", java.util.Collections.emptyList());
        model.addAttribute("hostedEvents", java.util.Collections.emptyList());
        model.addAttribute("firstName", oidcUser.getGivenName());
        String userId = oidcUser.getSubject();
        model.addAttribute("hostedEvents", eventService.getEventsByOwner(userId));
        for (var event : events) {
            var groups = travelGroupService.getFilteredGroups(event.getEventId(), null, null);
            if (!groups.isEmpty()) {
                model.addAttribute("groups", groups);
                break;
            }
        }
        return "home";
    }
}
