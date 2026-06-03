package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.repository.UserRepository;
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
    private final UserRepository userRepository;

    public AdminStatsController(AnalyticsService analyticsService, UserRepository userRepository) {
        this.analyticsService = analyticsService;
        this.userRepository = userRepository;
    }

    @AdminOnly
    @GetMapping("/statistics")
    public String adminStatistics(Model model) {
        model.addAttribute("adminStats", analyticsService.buildAdminStats());
        model.addAttribute("userCount", userRepository.count());
        return "admin-statistics";
    }
}
