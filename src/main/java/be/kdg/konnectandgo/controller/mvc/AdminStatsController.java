package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.security.AdminOnly;
import be.kdg.konnectandgo.service.AnalyticsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminStatsController {

    private final AnalyticsService analyticsService;

    public AdminStatsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @AdminOnly
    @GetMapping("/statistics")
    public String adminStatistics(Model model) {
        model.addAttribute("adminStats", analyticsService.buildAdminStats());
        return "admin-statistics";
    }
}
