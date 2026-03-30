package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.domain.JoinRequest;
import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.service.JoinRequestService;
import be.kdg.konnectandgo.service.TravelGroupService;
import be.kdg.konnectandgo.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/notifications")
public class NotificationsController {

    private final JoinRequestService joinRequestService;
    private final TravelGroupService travelGroupService;
    private final UserService userService;

    public NotificationsController(JoinRequestService joinRequestService,
                                   TravelGroupService travelGroupService,
                                   UserService userService) {
        this.joinRequestService = joinRequestService;
        this.travelGroupService = travelGroupService;
        this.userService = userService;
    }


    @GetMapping
    public String showNotifications(@AuthenticationPrincipal OidcUser oidcUser, Model model) {
        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<TravelGroup> hostedGroups = travelGroupService.getGroupsHostedByUser(currentUser.getUserId());

        List<JoinRequest> pendingRequests = hostedGroups.stream()
            .flatMap(group -> joinRequestService.findPendingRequestsByTravelGroup(group).stream())
            .collect(Collectors.toList());

        model.addAttribute("pendingRequests", pendingRequests);
        model.addAttribute("requestCount", pendingRequests.size());

        return "notifications";
    }


    @PostMapping("/accept")
    public String acceptRequest(@RequestParam Long requestId, @AuthenticationPrincipal OidcUser oidcUser) {
        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Use TravelGroupService method that handles member addition and chat membership
        travelGroupService.acceptJoinRequest(requestId, currentUser.getUserId());

        return "redirect:/notifications";
    }


    @PostMapping("/reject")
    public String rejectRequest(@RequestParam Long requestId, @AuthenticationPrincipal OidcUser oidcUser) {
        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        travelGroupService.rejectJoinRequest(requestId, currentUser.getUserId());

        return "redirect:/notifications";
    }


    @GetMapping("/count")
    @ResponseBody
    public int getPendingRequestCount(@AuthenticationPrincipal OidcUser oidcUser) {
        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<TravelGroup> hostedGroups = travelGroupService.getGroupsHostedByUser(currentUser.getUserId());

        return (int) hostedGroups.stream()
            .flatMap(group -> joinRequestService.findPendingRequestsByTravelGroup(group).stream())
            .count();
    }
}
