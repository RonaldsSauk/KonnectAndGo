package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.service.AnalyticsService;
import be.kdg.konnectandgo.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StatisticsController {

    private final UserService userService;
    private final AnalyticsService analyticsService;

    public StatisticsController(UserService userService, AnalyticsService analyticsService) {
        this.userService = userService;
        this.analyticsService = analyticsService;
    }

    @GetMapping("/statistics")
    public String statistics(@AuthenticationPrincipal OidcUser oidcUser, Model model) {
        if (oidcUser == null) {
            return "redirect:/login";
        }

        User user = userService.getUserByOriginalId(oidcUser.getSubject())
                .orElseThrow(() -> new IllegalStateException("User not found: " + oidcUser.getSubject()));

        AnalyticsService.UserStats stats = analyticsService.buildUserStats(user);

        String username = (user.getFirstName() != null ? user.getFirstName() : "")
                + (user.getLastName() != null ? " " + user.getLastName() : "");
        username = username.trim();
        if (username.isEmpty()) username = user.getEmail();

        model.addAttribute("username", username);
        model.addAttribute("email", user.getEmail());
        model.addAttribute("stats", stats);
        model.addAttribute("adminStats", analyticsService.buildAdminStats());
        return "statistics";
    }
}
