package be.kdg.konnectandgo.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

public class AppUserDetails extends User {

    private final String firstName;
    private final Long userId;

    public AppUserDetails(String username, String password, Collection<? extends GrantedAuthority> authorities, String firstName, Long userId) {
        super(username, password, authorities);
        this.firstName = firstName;
        this.userId = userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public Long getUserId() {
        return userId;
    }
}
