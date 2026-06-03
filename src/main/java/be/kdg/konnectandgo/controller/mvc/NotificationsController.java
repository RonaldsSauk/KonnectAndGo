package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.domain.Notification;
import be.kdg.konnectandgo.domain.TravelGroup;
import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.service.NotificationService;
import be.kdg.konnectandgo.service.TravelGroupService;
import be.kdg.konnectandgo.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/notifications")
public class NotificationsController {

    private final TravelGroupService travelGroupService;
    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationsController(TravelGroupService travelGroupService,
                                   NotificationService notificationService,
                                   UserService userService) {
        this.travelGroupService = travelGroupService;
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @GetMapping
    public String showHub(@AuthenticationPrincipal OidcUser oidcUser, Model model) {
        if (oidcUser == null) return "redirect:/login";

        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Long userId = currentUser.getUserId();

        model.addAttribute("pendingTripCount",
                travelGroupService.getPendingConfirmationGroupsForUser(userId).size());
        model.addAttribute("unreadAlertCount",
                notificationService.countUnreadForUser(userId));

        return "notifications";
    }

    @GetMapping("/trips")
    public String showTrips(@AuthenticationPrincipal OidcUser oidcUser, Model model) {
        if (oidcUser == null) return "redirect:/login";

        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Long userId = currentUser.getUserId();

        List<TravelGroup> allFinished = travelGroupService.getFinishedGroupsForUser(userId);

        Map<Long, Boolean> confirmationStatus = new LinkedHashMap<>();
        for (TravelGroup group : allFinished) {
            group.getMembers().stream()
                    .filter(m -> m.getUser().getUserId().equals(userId))
                    .findFirst()
                    .ifPresent(m -> confirmationStatus.put(group.getTravelGroupId(), m.getConfirmed()));
        }

        allFinished.sort(Comparator.comparingInt(g -> {
            Boolean status = confirmationStatus.get(g.getTravelGroupId());
            if (status == null) return 0;
            return Boolean.TRUE.equals(status) ? 1 : 2;
        }));

        model.addAttribute("travelGroups", allFinished);
        model.addAttribute("confirmationStatus", confirmationStatus);

        return "notifications-trips";
    }

    @GetMapping("/alerts")
    public String showAlerts(@AuthenticationPrincipal OidcUser oidcUser, Model model) {
        if (oidcUser == null) return "redirect:/login";

        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Long userId = currentUser.getUserId();

        List<Notification> notifications = notificationService.getNotificationsForUser(userId);
        notificationService.markAllReadForUser(userId);

        model.addAttribute("notifications", notifications);

        return "notifications-alerts";
    }

    @PostMapping("/confirm")
    public String confirmParticipation(
            @RequestParam Long groupId,
            @RequestParam boolean confirmed,
            @AuthenticationPrincipal OidcUser oidcUser) {
        if (oidcUser == null) return "redirect:/login";

        User currentUser = userService.getUserByEmail(oidcUser.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        travelGroupService.confirmParticipation(groupId, currentUser.getUserId(), confirmed);

        return "redirect:/notifications/trips";
    }
}
