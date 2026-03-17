package be.kdg.konnectandgo.controller.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/option")
public class OptionsController {

    /**
     * Show transport selection options for a direct address destination.
     * DECISION: This page allows users to select their preferred transport mode
     * before viewing groups going to their chosen destination.
     *
     * GET /option?startingLocation=<location>&destination=<location>
     */
    @GetMapping
    public String options(
            @RequestParam(required = false) String startingLocation,
            @RequestParam(required = false) String destination,
            Model model) {
        model.addAttribute("startingLocation", startingLocation);
        model.addAttribute("destination", destination);
        return "options";
    }
}


