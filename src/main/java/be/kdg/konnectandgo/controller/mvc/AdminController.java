package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.domain.UserRole;
import be.kdg.konnectandgo.security.AdminOnly;
import be.kdg.konnectandgo.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @AdminOnly
    @GetMapping
    public String adminDashboard() {
        return "admin-dashboard";
    }

    @AdminOnly
    @GetMapping("/manage-users")
    public ModelAndView manageUsers(@AuthenticationPrincipal OidcUser oidcUser) {
        var currentUser = userService.getUserByEmail(oidcUser.getEmail()).orElseThrow();
        var mav = new ModelAndView("admin-manage-users");

        var users = userService.getAllUsers();
        mav.addObject("users", users);
        mav.addObject("currentUserId", currentUser.getUserId());
        mav.addObject("userRoles", UserRole.values());

        long superadminCount = users.stream().filter(u -> u.getRole() == UserRole.SUPERADMIN).count();
        long adminCount = users.stream().filter(u -> u.getRole() == UserRole.ADMIN).count();
        long moderatorCount = users.stream().filter(u -> u.getRole() == UserRole.MODERATOR).count();

        mav.addObject("superadminCount", superadminCount);
        mav.addObject("adminCount", adminCount);
        mav.addObject("moderatorCount", moderatorCount);

        return mav;
    }

    @AdminOnly
    @PostMapping("/users/{userId}/role/{role}")
    public ModelAndView updateUserRole(@PathVariable Long userId,
                                       @PathVariable String role) {
        userService.updateUserRole(userId, role);
        return new ModelAndView("redirect:/admin/manage-users");
    }
}
