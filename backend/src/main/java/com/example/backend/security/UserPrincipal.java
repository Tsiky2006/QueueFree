package com.example.backend.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class UserPrincipal implements UserDetails {
    private final Integer id;
    private final String email;
    private final String role;
    private final Integer idEtablissement;

    public UserPrincipal(Integer id, String email, String role, Integer idEtablissement) {
        this.id = id;
        this.email = email;
        this.role = role;
        this.idEtablissement = idEtablissement;
    }

    public Integer getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public Integer getIdEtablissement() {
        return idEtablissement;
    }

    public boolean isClient() {
        return "CLIENT".equals(role);
    }

    public boolean isManager() {
        return "MANAGER".equals(role);
    }

    public boolean isResponsable() {
        return "RESPONSABLE".equals(role);
    }

    public boolean isStaff() {
        return isManager() || isResponsable();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() {
        return null;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
