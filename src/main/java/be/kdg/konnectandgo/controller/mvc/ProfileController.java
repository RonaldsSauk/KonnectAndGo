package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.domain.ReviewType;
import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.service.ReviewService;
import be.kdg.konnectandgo.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

@Controller
public class ProfileController {

    private final UserService userService;
    private final ReviewService reviewService;

    public ProfileController(UserService userService, ReviewService reviewService) {
        this.userService = userService;
        this.reviewService = reviewService;
    }

    @GetMapping("/profile")
    public String showProfilePage(@AuthenticationPrincipal OidcUser oidcUser, Model model) {
        if (oidcUser == null) {
            return "redirect:/login";
        }

        User user = userService.getUserByOriginalId(oidcUser.getSubject())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        long accountAgeDays = 0;
        if (user.getCreatedAt() != null) {
            accountAgeDays = ChronoUnit.DAYS.between(
                    user.getCreatedAt().atZone(ZoneId.systemDefault()).toLocalDate(),
                    LocalDate.now());
            if (accountAgeDays < 0) accountAgeDays = 0;
        }

        model.addAttribute("user", user);
        model.addAttribute("accountAgeDays", accountAgeDays);
        model.addAttribute("driverRating", reviewService.getStarRating(user.getUserId(), ReviewType.DRIVER));
        model.addAttribute("travellerRating", reviewService.getStarRating(user.getUserId(), ReviewType.TRAVELLER));
        return "profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(
            @AuthenticationPrincipal OidcUser oidcUser,
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            @RequestParam("birthday") LocalDate birthday) {

        User user = userService.getUserByOriginalId(oidcUser.getSubject())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        userService.updateUserProfile(user.getUserId(), firstName.trim(), lastName.trim(), birthday);
        return "redirect:/profile";
    }

    @PostMapping("/profile/delete")
    public String deleteAccount(
            @AuthenticationPrincipal OidcUser oidcUser,
            HttpServletRequest request,
            HttpServletResponse response) {

        User user = userService.getUserByOriginalId(oidcUser.getSubject())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        userService.deleteUser(user.getUserId());

        new SecurityContextLogoutHandler().logout(request, response,
                SecurityContextHolder.getContext().getAuthentication());

        return "redirect:/login";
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
