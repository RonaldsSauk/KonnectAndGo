package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.security.AdminOnly;
import be.kdg.konnectandgo.service.AnalyticsService;
import be.kdg.konnectandgo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminStatsController {

    private final AnalyticsService analyticsService;
    private final UserService userService;

    public AdminStatsController(AnalyticsService analyticsService, UserService userService) {
        this.analyticsService = analyticsService;
        this.userService = userService;
    }

    @AdminOnly
    @GetMapping("/statistics")
    public String adminStatistics(Model model) {
        model.addAttribute("adminStats", analyticsService.buildAdminStats());
        model.addAttribute("userCount", userService.getUserCount());
        return "admin-statistics";
    }
}
