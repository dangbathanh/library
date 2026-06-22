package com.project.library.user.internal.security;

import com.project.library.user.api.dto.UserCredentials;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public record UserPrincipal(UserCredentials userCredentials) implements UserDetails {
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();

        if (userCredentials.roles() != null) {
            userCredentials.roles().forEach(role ->
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + role))
            );
        }

        if (userCredentials.permissions() != null) {
            userCredentials.permissions().forEach(permission ->
                    authorities.add(new SimpleGrantedAuthority(permission))
            );
        }

        return authorities;
    }

    public UUID getId() {
        return userCredentials.id();
    }

    @Override
    public String getPassword() {
        return userCredentials.password();
    }

    @Override
    public String getUsername() {
        return userCredentials.username();
    }
}
