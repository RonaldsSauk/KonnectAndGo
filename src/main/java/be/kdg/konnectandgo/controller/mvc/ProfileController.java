package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.service.UserService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/complete-profile")
    public String showCompleteProfilePage() {
        return "complete-profile";
    }

    @PostMapping("/complete-profile")
    public String saveProfileData(
            @RequestParam("birthday") LocalDate birthday,
            @RequestParam("program") String program,
            OAuth2AuthenticationToken token) {

        String email = token.getPrincipal().getAttribute("email");

        userService.completeUserProfile(email, birthday, program);

        return "redirect:/";
    }
}