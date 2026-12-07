package com.motolink.security;

import com.motolink.user.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

// Userul logat, asa cum il tine minte Spring Security in sesiune.
// In Controller il primim cu @AuthenticationPrincipal CurrentUser currentUser.
public class CurrentUser implements UserDetails {

    private final Long id;
    private final String username;
    private final String passwordHash;

    public CurrentUser(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.passwordHash = user.getPasswordHash();
    }

    public Long getId() {
        return id;
    }

    @Override
    public String getUsername() {
        return username;
    }

    // Spring Security compara parola introdusa cu acest hash (BCrypt)
    @Override
    public String getPassword() {
        return passwordHash;
    }

    // Nu avem roluri (admin etc.) in MVP: toti userii au aceleasi drepturi
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }
}
