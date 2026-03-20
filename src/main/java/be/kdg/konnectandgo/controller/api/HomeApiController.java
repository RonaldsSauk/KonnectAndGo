package be.kdg.konnectandgo.controller.api;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.util.Map;

@RestController
@RequestMapping("/api/home")
public class HomeApiController {

    @GetMapping("/user")
    public ResponseEntity<Map<String, String>> getCurrentUser(@AuthenticationPrincipal OidcUser oidcUser) {
        return ResponseEntity.ok(Map.of("firstName", oidcUser.getGivenName()));
    }
}
