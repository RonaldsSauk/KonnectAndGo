package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.service.EventService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/travel")
public class TravelController {

    private final EventService eventService;

    public TravelController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public String travel(
            @RequestParam(required = false) String start,
            Model model) {
        GroupEndpoint startEndpoint = GroupEndpoint.parse(start);
        model.addAttribute("start", start);
        model.addAttribute("startEndpoint", startEndpoint);
        model.addAttribute("events", eventService.getAllEvents());
        return "travel";
    }

    @GetMapping("/transport")
    public String transport(
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String dest,
            Model model) {
        GroupEndpoint startEndpoint = GroupEndpoint.parse(start);
        GroupEndpoint destEndpoint = GroupEndpoint.parse(dest);
        model.addAttribute("start", start);
        model.addAttribute("dest", dest);
        model.addAttribute("startEndpoint", startEndpoint);
        model.addAttribute("destEndpoint", destEndpoint);
        model.addAttribute("events", eventService.getAllEvents());
        return "transport";
    }
}
