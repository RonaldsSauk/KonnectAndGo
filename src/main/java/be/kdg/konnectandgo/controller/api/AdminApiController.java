package be.kdg.konnectandgo.controller.api;

import be.kdg.konnectandgo.domain.UserRole;
import be.kdg.konnectandgo.security.AdminOnly;
import be.kdg.konnectandgo.security.SuperadminOnly;
import be.kdg.konnectandgo.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.NOT_FOUND;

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
        if (roleStr == null) {
            return ResponseEntity.badRequest().build();
        }

        try {
            UserRole newRole = UserRole.valueOf(roleStr.toUpperCase());
            var user = userService.getUserById(userId);

            if (user.isEmpty()) {
                return ResponseEntity.status(NOT_FOUND).build();
            }

            user.get().setRole(newRole);
            userService.saveUser(user.get());

            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @SuperadminOnly
    @PostMapping("/users/{userId}/make-superadmin")
    public ResponseEntity<Void> makeSuperadmin(@PathVariable Long userId) {
        var user = userService.getUserById(userId);

        if (user.isEmpty()) {
            return ResponseEntity.status(NOT_FOUND).build();
        }

        user.get().setRole(UserRole.SUPERADMIN);
        userService.saveUser(user.get());

        return ResponseEntity.noContent().build();
    }

    @SuperadminOnly
    @PostMapping("/users/{userId}/make-admin")
    public ResponseEntity<Void> makeAdmin(@PathVariable Long userId) {
        var user = userService.getUserById(userId);

        if (user.isEmpty()) {
            return ResponseEntity.status(NOT_FOUND).build();
        }

        user.get().setRole(UserRole.ADMIN);
        userService.saveUser(user.get());

        return ResponseEntity.noContent().build();
    }

    @AdminOnly
    @PostMapping("/users/{userId}/make-moderator")
    public ResponseEntity<Void> makeModerator(@PathVariable Long userId) {
        var user = userService.getUserById(userId);

        if (user.isEmpty()) {
            return ResponseEntity.status(NOT_FOUND).build();
        }

        user.get().setRole(UserRole.MODERATOR);
        userService.saveUser(user.get());

        return ResponseEntity.noContent().build();
    }

    @AdminOnly
    @PostMapping("/users/{userId}/make-user")
    public ResponseEntity<Void> makeUser(@PathVariable Long userId) {
        var user = userService.getUserById(userId);

        if (user.isEmpty()) {
            return ResponseEntity.status(NOT_FOUND).build();
        }

        user.get().setRole(UserRole.USER);
        userService.saveUser(user.get());

        return ResponseEntity.noContent().build();
    }
}
