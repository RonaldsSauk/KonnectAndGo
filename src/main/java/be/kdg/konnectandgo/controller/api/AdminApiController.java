package be.kdg.konnectandgo.controller.api;

import be.kdg.konnectandgo.domain.UserRole;
import be.kdg.konnectandgo.security.AdminOnly;
import be.kdg.konnectandgo.security.SuperadminOnly;
import be.kdg.konnectandgo.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminApiController {

    private final UserService userService;

    public AdminApiController(UserService userService) {
        this.userService = userService;
    }

    @AdminOnly
    @PatchMapping("/users/{userId}/role")
    public ResponseEntity<Void> updateUserRole(@PathVariable Long userId,
                                               @RequestBody Map<String, String> request) {
        var roleStr = request.get("role");
        if (roleStr == null) return ResponseEntity.badRequest().build();
        if (!userService.updateUserRole(userId, roleStr)) return ResponseEntity.badRequest().build();
        return ResponseEntity.noContent().build();
    }

    @SuperadminOnly
    @PostMapping("/users/{userId}/make-superadmin")
    public ResponseEntity<Void> makeSuperadmin(@PathVariable Long userId) {
        if (!userService.updateUserRole(userId, UserRole.SUPERADMIN)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }

    @SuperadminOnly
    @PostMapping("/users/{userId}/make-admin")
    public ResponseEntity<Void> makeAdmin(@PathVariable Long userId) {
        if (!userService.updateUserRole(userId, UserRole.ADMIN)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }

    @AdminOnly
    @PostMapping("/users/{userId}/make-moderator")
    public ResponseEntity<Void> makeModerator(@PathVariable Long userId) {
        if (!userService.updateUserRole(userId, UserRole.MODERATOR)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }

    @AdminOnly
    @PostMapping("/users/{userId}/make-user")
    public ResponseEntity<Void> makeUser(@PathVariable Long userId) {
        if (!userService.updateUserRole(userId, UserRole.USER)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
