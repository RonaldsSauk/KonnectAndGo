package be.kdg.konnectandgo.config;

import be.kdg.konnectandgo.service.NotificationService;
import be.kdg.konnectandgo.service.TravelGroupService;
import be.kdg.konnectandgo.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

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

    @ModelAttribute
    public void addMenuAttributes(@AuthenticationPrincipal OidcUser oidcUser, Model model) {
        if (oidcUser == null) return;
        userService.getUserByEmail(oidcUser.getEmail()).ifPresent(user -> {
            int confirmations = travelGroupService.getPendingConfirmationGroupsForUser(user.getUserId()).size();
            int unreadNotifications = notificationService.countUnreadForUser(user.getUserId());
            model.addAttribute("pendingNotificationCount", confirmations + unreadNotifications);
            model.addAttribute("menuUserFirstName", user.getFirstName());
        });
    }
}
