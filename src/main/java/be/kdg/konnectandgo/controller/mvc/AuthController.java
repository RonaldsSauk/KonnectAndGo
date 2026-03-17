package be.kdg.konnectandgo.controller.mvc;


import be.kdg.konnectandgo.controller.api.dto.RegisterUserRequest;
import be.kdg.konnectandgo.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam(required = false) LocalDate birthday,
            @RequestParam String email,
            @RequestParam(required = false) String program,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            HttpServletRequest request,
            Model model
    ) throws ServletException {

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            return "register";
        }

        if (!userService.isAllowedStudentEmail(email)) {
            model.addAttribute("error", "Email must end with @student.kdg.be");
            return "register";
        }

        try {
            RegisterUserRequest dto = new RegisterUserRequest(
                    firstName,
                    lastName,
                    birthday,
                    email,
                    program,
                    password,
                    confirmPassword
            );

            userService.registerUser(dto);

            if (request.getUserPrincipal() != null) {
                // Properly logout the current user
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth != null) {
                    new SecurityContextLogoutHandler().logout(request, null, auth);
                }
            }

            request.login(email.trim().toLowerCase(), password);

            return "redirect:/";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    /**
     * POST /logout
     * Properly logout the user and invalidate the session
     */
    @PostMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        // Get current authentication
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null) {
            // Use Spring Security's logout handler
            new SecurityContextLogoutHandler().logout(request, response, auth);
        }

        // Invalidate the session
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        // Clear security context
        SecurityContextHolder.clearContext();

        return "redirect:/login?logout=true";
    }
}
