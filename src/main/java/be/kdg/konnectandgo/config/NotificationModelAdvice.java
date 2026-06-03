package be.kdg.konnectandgo.config;

import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.service.NotificationService;
import be.kdg.konnectandgo.service.TravelGroupService;
import be.kdg.konnectandgo.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice(annotations = Controller.class)
public class NotificationModelAdvice {

    private final TravelGroupService travelGroupService;
    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationModelAdvice(TravelGroupService travelGroupService,
                                   NotificationService notificationService,
                                   UserService userService) {
        this.travelGroupService = travelGroupService;
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @ModelAttribute("pendingNotificationCount")
    public int pendingNotificationCount(@AuthenticationPrincipal OidcUser oidcUser) {
        if (oidcUser == null) return 0;
        return userService.getUserByEmail(oidcUser.getEmail())
                .map(user -> {
                    int confirmations = travelGroupService.getPendingConfirmationGroupsForUser(user.getUserId()).size();
                    int unreadNotifications = notificationService.countUnreadForUser(user.getUserId());
                    return confirmations + unreadNotifications;
                })
                .orElse(0);
    }

    @ModelAttribute("menuUserFirstName")
    public String menuUserFirstName(@AuthenticationPrincipal OidcUser oidcUser) {
        if (oidcUser == null) return null;
        return userService.getUserByEmail(oidcUser.getEmail())
                .map(User::getFirstName)
                .orElse(null);
    }
}
