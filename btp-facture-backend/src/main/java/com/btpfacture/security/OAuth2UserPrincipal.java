package com.btpfacture.security;

import com.btpfacture.entity.User;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.Map;

/**
 * Adaptation entre OAuth2User de Spring Security et notre CustomUserDetails.
 * Nécessaire car spring-security-oauth2 retourne un OAuth2User différent de
 * UserDetails.
 */
public class OAuth2UserPrincipal implements OAuth2User {

    private final User user;
    private final Map<String, Object> attributes;

    public OAuth2UserPrincipal(User user, Map<String, Object> attributes) {
        this.user = user;
        this.attributes = attributes;
    }

    public User getUser() {
        return user;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public Collection<? extends org.springframework.security.core.GrantedAuthority> getAuthorities() {
        return java.util.List.of(
                new org.springframework.security.core.authority.SimpleGrantedAuthority(
                        user.getRole().name()));
    }

    @Override
    public String getName() {
        return user.getEmail();
    }
}
