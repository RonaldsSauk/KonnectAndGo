package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UserStatusController {

    private final UserService userService;

    public UserStatusController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/suspended")
    public String suspended(@AuthenticationPrincipal OidcUser oidcUser) {
        if (oidcUser == null) return "redirect:/";
        return userService.getUserByEmail(oidcUser.getEmail())
                .filter(User::isSuspended)
                .map(u -> "suspended")
                .orElse("redirect:/");
    }

    @GetMapping("/blocked")
    public String blocked(@AuthenticationPrincipal OidcUser oidcUser) {
        if (oidcUser == null) return "redirect:/";
        return userService.getUserByEmail(oidcUser.getEmail())
                .filter(User::isBlocked)
                .map(u -> "blocked")
                .orElse("redirect:/");
    }
}
