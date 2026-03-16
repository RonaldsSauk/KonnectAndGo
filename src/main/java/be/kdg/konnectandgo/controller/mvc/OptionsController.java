package be.kdg.konnectandgo.controller.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/option")
public class OptionsController {

    @GetMapping
    public String options() {
        return "options";
    }
}
