package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.domain.JoinRequest;
import be.kdg.konnectandgo.domain.JoinRequestStatus;
import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.repository.JoinRequestRepository;
import be.kdg.konnectandgo.service.TravelGroupService;
import be.kdg.konnectandgo.service.UserService;
import be.kdg.konnectandgo.security.AppUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/notifications")
public class NotificationsController {

    private final JoinRequestRepository joinRequestRepository;
    private final TravelGroupService travelGroupService;
    private final UserService userService;

    public NotificationsController(JoinRequestRepository joinRequestRepository,
                                   TravelGroupService travelGroupService,
                                   UserService userService) {
        this.joinRequestRepository = joinRequestRepository;
        this.travelGroupService = travelGroupService;
        this.userService = userService;
    }

    /**
     * GET /notifications
     * Show all pending join requests for groups hosted by the current user
     */
    @GetMapping
    public String showNotifications(Authentication authentication, Model model) {
        AppUserDetails userDetails = (AppUserDetails) authentication.getPrincipal();
        Long userId = userDetails.getUserId();

        // Get all groups hosted by this user
        List<TravelGroup> hostedGroups = travelGroupService.getGroupsHostedByUser(userId);

        // Get all pending requests for these groups
        List<JoinRequest> pendingRequests = hostedGroups.stream()
            .flatMap(group -> joinRequestRepository.findByTravelGroupAndStatus(group, JoinRequestStatus.PENDING).stream())
            .collect(Collectors.toList());

        model.addAttribute("pendingRequests", pendingRequests);
        model.addAttribute("requestCount", pendingRequests.size());

        return "notifications";
    }

    /**
     * POST /notifications/accept
     * Accept a join request and add the user to the group
     */
    @PostMapping("/accept")
    public String acceptRequest(@RequestParam Long requestId, Authentication authentication) {
        JoinRequest request = joinRequestRepository.findById(requestId)
            .orElseThrow(() -> new IllegalArgumentException("Request not found: " + requestId));

        // Verify the current user is the host
        AppUserDetails userDetails = (AppUserDetails) authentication.getPrincipal();
        Long userId = userDetails.getUserId();

        TravelGroup group = request.getTravelGroup();
        if (group.getHost() == null || !group.getHost().getUserId().equals(userId)) {
            throw new IllegalArgumentException("You are not the host of this group");
        }

        // Update request status
        request.setStatus(JoinRequestStatus.ACCEPTED);
        request.setRespondedAt(LocalDateTime.now());
        joinRequestRepository.save(request);

        // Add user to group
        travelGroupService.joinGroup(group.getTravelGroupId(), request.getRequester().getUserId());

        return "redirect:/notifications";
    }

    /**
     * POST /notifications/reject
     * Reject a join request
     */
    @PostMapping("/reject")
    public String rejectRequest(@RequestParam Long requestId, Authentication authentication) {
        JoinRequest request = joinRequestRepository.findById(requestId)
            .orElseThrow(() -> new IllegalArgumentException("Request not found: " + requestId));

        // Verify the current user is the host
        AppUserDetails userDetails = (AppUserDetails) authentication.getPrincipal();
        Long userId = userDetails.getUserId();

        TravelGroup group = request.getTravelGroup();
        if (group.getHost() == null || !group.getHost().getUserId().equals(userId)) {
            throw new IllegalArgumentException("You are not the host of this group");
        }

        // Update request status
        request.setStatus(JoinRequestStatus.REJECTED);
        request.setRespondedAt(LocalDateTime.now());
        joinRequestRepository.save(request);

        return "redirect:/notifications";
    }

    /**
     * GET /notifications/count
     * Get count of pending requests (for badge/indicator)
     */
    @GetMapping("/count")
    @ResponseBody
    public int getPendingRequestCount(Authentication authentication) {
        AppUserDetails userDetails = (AppUserDetails) authentication.getPrincipal();
        Long userId = userDetails.getUserId();

        List<TravelGroup> hostedGroups = travelGroupService.getGroupsHostedByUser(userId);

        return (int) hostedGroups.stream()
            .flatMap(group -> joinRequestRepository.findByTravelGroupAndStatus(group, JoinRequestStatus.PENDING).stream())
            .count();
    }
}

