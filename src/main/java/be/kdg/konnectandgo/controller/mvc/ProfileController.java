package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.controller.api.dto.CompleteProfileRequest;
import be.kdg.konnectandgo.service.UserService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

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
    public String saveProfileData(@ModelAttribute CompleteProfileRequest request,
                                  OAuth2AuthenticationToken token) {
        String email = token.getPrincipal().getAttribute("email");
        userService.completeUserProfile(email, request.birthday(), request.program());
        return "redirect:/";
    }
}
