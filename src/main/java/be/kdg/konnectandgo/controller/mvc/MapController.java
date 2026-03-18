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


    @GetMapping("/event-transport")
    public String eventTransportOptions(@RequestParam Long eventId, Model model) {
        var event = eventService.getEventById(eventId)
            .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));
        model.addAttribute("event", event);
        return "event-transport";
    }
}

