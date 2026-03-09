package be.kdg.konnectandgo.controller.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/host-event")
public class HostEventController {

    @GetMapping
    public String hostEventForm() {
        return "host-event";
    }

    @PostMapping
    public String hostEventSubmit() {
        // TODO: wire to EventService
        return "redirect:/";
    }
}
