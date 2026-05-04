package be.kdg.konnectandgo.controller.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

// Replaced by TransportController at /travel/transport
@Controller
@RequestMapping("/option")
class OptionsController {
    @GetMapping
    public String redirect() {
        return "redirect:/travel/transport";
    }
}


