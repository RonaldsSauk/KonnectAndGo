package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.service.EventService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/travel")
public class TravelController {

    private final EventService eventService;

    public TravelController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public String travel(Model model) {
        model.addAttribute("events", eventService.getAllEvents());
        return "travel";
    }
}
