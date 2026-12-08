package com.example.library_management_system.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.example.library_management_system.entity.Role;
import com.example.library_management_system.exception.BusinessRuleException;

public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;
    private final Role role;
    private final Long memberId;

    public UserPrincipal(Long id, String username, String password, Role role, Long memberId) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.memberId = memberId;
    }

    public Long getId() {
        return id;
    }

    public Role getRole() {
        return role;
    }

    public Long getMemberId() {
        return memberId;
    }

    public Long requireMemberId() {
        if (memberId == null) {
            throw new BusinessRuleException("This account has no member profile");
        }
        return memberId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }
}