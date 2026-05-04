package com.btpfacture.security;

import com.btpfacture.entity.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Implémentation de UserDetails enrichie avec les informations métier.
 * Contient userId et tenantId pour l'isolation multi-tenant dans les services.
 */
@Getter
public class CustomUserDetails implements UserDetails {

    private final Long userId;
    private final Long tenantId;
    private final String tenantNom;
    private final String email;
    private final String password;
    private final Collection<? extends GrantedAuthority> authorities;
    private final boolean actif;

    private CustomUserDetails(Long userId, Long tenantId, String tenantNom, String email,
            String password, Collection<? extends GrantedAuthority> authorities,
            boolean actif) {
        this.userId = userId;
        this.tenantId = tenantId;
        this.tenantNom = tenantNom;
        this.email = email;
        this.password = password;
        this.authorities = authorities;
        this.actif = actif;
    }

    public static CustomUserDetails from(User user) {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority(user.getRole().name()));
        return new CustomUserDetails(
                user.getId(),
                user.getTenant().getId(),
                user.getTenant().getNom(),
                user.getEmail(),
                user.getPassword(),
                authorities,
                user.isActif());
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
        return actif;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return actif;
    }
}
