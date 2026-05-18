package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.domain.BugCategory;
import be.kdg.konnectandgo.service.BugReportService;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BugReportController {

    private final BugReportService bugReportService;

    public BugReportController(BugReportService bugReportService) {
        this.bugReportService = bugReportService;
    }

    private String getUserEmail(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof OAuth2User) {
            OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
            return oAuth2User.getAttribute("email");
        }
        return authentication != null ? authentication.getName() : null;
    }

    @GetMapping("/report")
    public String showReportForm(Model model, Authentication authentication) {
        model.addAttribute("categories", BugCategory.values());

        if (authentication != null && authentication.isAuthenticated()) {
            String userEmail = getUserEmail(authentication);
            model.addAttribute("userEmail", userEmail);
        }

        return "bug-report";
    }

    @PostMapping("/report")
    public String submitReport(
            @RequestParam("category") String category,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            Authentication authentication,
            Model model) {

        try {
            String userEmail = getUserEmail(authentication);
            BugCategory bugCategory = BugCategory.valueOf(category);
            bugReportService.submitBugReport(bugCategory, title, description, userEmail);
            model.addAttribute("success", true);
            model.addAttribute("message", "Thank you! Your bug report has been submitted successfully.");
        } catch (Exception e) {
            model.addAttribute("success", false);
            model.addAttribute("message", "An error occurred while submitting your report. Please try again.");
        }

        model.addAttribute("categories", BugCategory.values());
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("userEmail", getUserEmail(authentication));
        }
        return "bug-report";
    }
}
