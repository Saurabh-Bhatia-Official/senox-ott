package com.senox.ott.config;

import com.senox.ott.user.AdminSubRole;
import com.senox.ott.user.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public record SecurityUser(
        Long userId,
        String email,
        Role role,
        AdminSubRole adminSubRole
) implements UserDetails {

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> auths = new ArrayList<>();
        auths.add(new SimpleGrantedAuthority("ROLE_" + role.name()));
        if (adminSubRole != null) {
            auths.add(new SimpleGrantedAuthority("ROLE_" + adminSubRole.name()));
        }
        return auths;
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return email;
    }
}
