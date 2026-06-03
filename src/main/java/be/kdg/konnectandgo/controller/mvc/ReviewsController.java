package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.service.ReviewService;
import be.kdg.konnectandgo.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/reviews")
public class ReviewsController {

    private final UserService userService;
    private final ReviewService reviewService;

    public ReviewsController(UserService userService, ReviewService reviewService) {
        this.userService = userService;
        this.reviewService = reviewService;
    }

    @GetMapping
    public String showReviews(@AuthenticationPrincipal OidcUser oidcUser, Model model) {
        if (oidcUser == null) return "redirect:/login";

        var currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        model.addAttribute("reviewableGroups",
                reviewService.getReviewableGroupsForUser(currentUser.getUserId()));

        return "reviews";
    }


    @PostMapping("/review")
    public String submitReview(
            @RequestParam Long revieweeId,
            @RequestParam int rating,
            @RequestParam Long travelGroupId,
            @AuthenticationPrincipal OidcUser oidcUser) {
        if (oidcUser == null) {
            return "redirect:/login";
        }

        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        reviewService.submitReview(currentUser.getUserId(), revieweeId, rating, travelGroupId);

        return "redirect:/reviews";
    }
}
