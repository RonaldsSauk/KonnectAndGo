package be.kdg.konnectandgo.service;

import be.kdg.konnectandgo.domain.User;
import be.kdg.konnectandgo.domain.UserRole;
import be.kdg.konnectandgo.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class OAuth2UserService extends OidcUserService {

    private static final Logger log = LoggerFactory.getLogger(OAuth2UserService.class);

    private final UserRepository userRepository;

    public OAuth2UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);
        String email = oidcUser.getEmail();

        if (email == null || !email.toLowerCase().endsWith("@student.kdg.be")) {
            throw new OAuth2AuthenticationException("Unauthorized domain. Please use your @student.kdg.be email.");
        }

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setEmail(email);
                    newUser.setRole(UserRole.USER);
                    return newUser;
                });
        user.setOriginalId(oidcUser.getSubject());
        user.setFirstName(oidcUser.getGivenName());
        user.setLastName(oidcUser.getFamilyName());
        String picture = oidcUser.getAttribute("picture");
        if (picture != null) {
            user.setProfilePictureUrl(picture);
        }
        userRepository.save(user);

        // Add role as authority to the OidcUser
        Set<GrantedAuthority> authorities = new HashSet<>(oidcUser.getAuthorities());
        String roleAuthority = "ROLE_" + user.getRole().toString();
        authorities.add(new SimpleGrantedAuthority(roleAuthority));
        log.debug("OAuth2 Login: {} - Adding authority: {}", email, roleAuthority);

        return new DefaultOidcUser(authorities, oidcUser.getIdToken(), oidcUser.getUserInfo());
    }
}