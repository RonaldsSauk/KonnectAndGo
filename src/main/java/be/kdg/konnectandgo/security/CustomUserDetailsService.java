package be.kdg.konnectandgo.security;

import be.kdg.konnectandgo.service.UserService;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserService userService;

    public CustomUserDetailsService(UserService userService) {
        this.userService = userService;
    }

    @Override
    public @NonNull UserDetailsImpl loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        var userOptional = userService.getUserByEmail(username);
        return userOptional.map(user ->
                        new UserDetailsImpl(
                                user.getUserId(),
                                user.getEmail(),
                                "",
                                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().toString()))
                        ))
                .orElseThrow(() -> new UsernameNotFoundException(username));
    }
}
