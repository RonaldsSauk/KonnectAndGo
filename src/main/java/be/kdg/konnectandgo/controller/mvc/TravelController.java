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
}
