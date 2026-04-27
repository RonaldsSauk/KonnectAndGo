package be.kdg.konnectandgo.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

@Getter
public class UserDetailsImpl extends User {
    private final long userId;

    public UserDetailsImpl(long userId, String username, String password, Collection<GrantedAuthority> authorities) {
        super(username, password, authorities);
        this.userId = userId;
    }

}
