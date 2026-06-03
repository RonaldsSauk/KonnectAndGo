package be.kdg.konnectandgo.security;

import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Optional;

@Component
public class ProfileCompletionInterceptor implements HandlerInterceptor {

    private final UserRepository userRepository;

    public ProfileCompletionInterceptor(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) throws Exception {
        String requestURI = request.getRequestURI();

        // 1. Let public resources and our specific profile-completion URLs pass through freely!
        if (requestURI.startsWith("/css") || requestURI.startsWith("/js") || requestURI.startsWith("/images") ||
                requestURI.equals("/complete-profile") || requestURI.equals("/login") ||
                requestURI.startsWith("/oauth2") || requestURI.startsWith("/error")) {
            return true;
        }

        // 2. Get the currently logged-in user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated() && authentication instanceof OAuth2AuthenticationToken oauthToken) {
            String email = oauthToken.getPrincipal() != null ? oauthToken.getPrincipal().getAttribute("email") : null;

            // 3. Check the database
            Optional<User> userOpt = userRepository.findByEmailIgnoreCase(email);
            if (userOpt.isPresent()) {
                User user = userOpt.get();

                // 4. If missing crucial info, force them to the setup page
                if (user.getBirthday() == null || user.getProgram() == null) {
                    response.sendRedirect("/complete-profile");
                    return false; // Stop them from accessing the original page
                }
            }
        }

        return true;
    }
}
