package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.domain.TravelGroupMember;
import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.service.ReviewService;
import be.kdg.konnectandgo.service.TravelGroupService;
import be.kdg.konnectandgo.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/reviews")
public class ReviewsController {

    private final TravelGroupService travelGroupService;
    private final UserService userService;
    private final ReviewService reviewService;

    public ReviewsController(TravelGroupService travelGroupService,
                             UserService userService,
                             ReviewService reviewService) {
        this.travelGroupService = travelGroupService;
        this.userService = userService;
        this.reviewService = reviewService;
    }


    @GetMapping
    public String showReviews(@AuthenticationPrincipal OidcUser oidcUser, Model model) {
        if (oidcUser == null) {
            return "redirect:/login";
        }

        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<TravelGroup> finishedGroups = travelGroupService.getFinishedGroupsForUser(currentUser.getUserId())
                .stream()
                .filter(g -> g.getMembers().stream()
                        .anyMatch(m -> m.getUser().getUserId().equals(currentUser.getUserId())
                                    && !Boolean.FALSE.equals(m.getConfirmed())))
                .collect(Collectors.toList());

        Map<TravelGroup, List<User>> reviewableGroups = new HashMap<>();
        for (TravelGroup group : finishedGroups) {
            List<User> membersToReview = group.getMembers().stream()
                    .map(TravelGroupMember::getUser)
                    .filter(user -> !user.getUserId().equals(currentUser.getUserId()))
                    .filter(user -> !reviewService.hasReviewedInGroup(currentUser.getUserId(), user.getUserId(), group.getTravelGroupId()))
                    .collect(Collectors.toList());

            if (!membersToReview.isEmpty()) {
                reviewableGroups.put(group, membersToReview);
            }
        }

        model.addAttribute("reviewableGroups", reviewableGroups);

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
