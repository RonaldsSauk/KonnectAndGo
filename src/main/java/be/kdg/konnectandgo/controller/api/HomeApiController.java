package be.kdg.konnectandgo.controller.api;

import be.kdg.konnectandgo.security.AppUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/home")
public class HomeApiController {

    @GetMapping("/user")
    public ResponseEntity<Map<String, String>> getCurrentUser(@AuthenticationPrincipal AppUserDetails userDetails) {
        return ResponseEntity.ok(Map.of("firstName", userDetails.getFirstName()));
    }
}
