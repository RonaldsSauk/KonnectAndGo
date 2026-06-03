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
public class UserStatusInterceptor implements HandlerInterceptor {

    private final UserRepository userRepository;

    public UserStatusInterceptor(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) throws Exception {
        String uri = request.getRequestURI();

        if (uri.startsWith("/css") || uri.startsWith("/js") || uri.startsWith("/images") ||
                uri.equals("/suspended") || uri.equals("/blocked") ||
                uri.equals("/login") || uri.startsWith("/oauth2") ||
                uri.startsWith("/error") || uri.equals("/logout")) {
            return true;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof OAuth2AuthenticationToken oauthToken) {
            String email = oauthToken.getPrincipal() != null ? oauthToken.getPrincipal().getAttribute("email") : null;
            Optional<User> userOpt = userRepository.findByEmailIgnoreCase(email);

            if (userOpt.isPresent()) {
                User user = userOpt.get();

                if (user.isBlocked()) {
                    response.sendRedirect("/blocked");
                    return false;
                }

                if (user.isSuspended()) {
                    response.sendRedirect("/suspended");
                    return false;
                }
            }
        }

        return true;
    }
}
