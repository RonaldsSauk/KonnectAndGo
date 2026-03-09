package be.kdg.konnectandgo.controller.api;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/home")
public class HomeApiController {

    @GetMapping("/user")
    public ResponseEntity<Map<String, String>> getCurrentUser(HttpSession session) {
        String firstName = (String) session.getAttribute("firstName");
        return ResponseEntity.ok(Map.of("firstName", firstName != null ? firstName : "User"));
    }
}
