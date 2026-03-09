package be.kdg.konnectandgo.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

public class AppUserDetails extends User {

    private final String firstName;

    public AppUserDetails(String username, String password, Collection<? extends GrantedAuthority> authorities, String firstName) {
        super(username, password, authorities);
        this.firstName = firstName;
    }

    public String getFirstName() {
        return firstName;
    }
}
