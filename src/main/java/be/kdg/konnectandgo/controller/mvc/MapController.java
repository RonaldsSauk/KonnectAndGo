package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.service.EventService;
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
    public String map(Model model) {
        model.addAttribute("events", eventService.getAllEvents());
        return "map";
    }

    /**
     * Show transport selection page for a specific event.
     * DECISION: This is an intermediate page that allows users to select
     * their preferred transport before viewing groups for that event.
     *
     * GET /event-transport?eventId=<id>
     */
    @GetMapping("/event-transport")
    public String eventTransportOptions(@RequestParam Long eventId, Model model) {
        var event = eventService.getEventById(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
        model.addAttribute("event", event);
        return "event-transport";
    }
}

