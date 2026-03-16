package be.kdg.konnectandgo.controller.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/where")
public class WhereController {

    @GetMapping
    public String where() {
        return "where";
    }
}
