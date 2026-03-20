package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.domain.UserRole;
import be.kdg.konnectandgo.repository.UserRepository;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
public class OAuth2UserService extends OidcUserService {

    private final UserRepository userRepository;

    public OAuth2UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);
        String email = oidcUser.getEmail();

        // Strict Domain Validation
        if (email == null || !email.toLowerCase().endsWith("@student.kdg.be")) {
            throw new OAuth2AuthenticationException("Unauthorized domain. Please use your @student.kdg.be email.");
        }

        // Find or create the user in the database
        userRepository.findByEmailIgnoreCase(email)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setEmail(email);
                    newUser.setOriginalId(oidcUser.getSubject());
                    newUser.setFirstName(oidcUser.getGivenName());
                    newUser.setLastName(oidcUser.getFamilyName());
                    newUser.setRole(UserRole.USER);
                    return userRepository.save(newUser);
                });

        // Return the standard Google user
        return oidcUser;
    }
}