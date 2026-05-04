package com.btpfacture.util;

import com.btpfacture.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Utilitaires pour accéder au contexte de sécurité Spring.
 * Extrait l'utilisateur courant sans coupler les services à Spring Security.
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * Retourne le {@link CustomUserDetails} de l'utilisateur authentifié courant.
     *
     * @throws IllegalStateException si aucun utilisateur n'est authentifié
     */
    public static CustomUserDetails getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("Aucun utilisateur authentifié dans le contexte de sécurité.");
        }
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof CustomUserDetails userDetails)) {
            throw new IllegalStateException("Principal de type inattendu : " + principal.getClass().getName());
        }
        return userDetails;
    }

    /**
     * Retourne l'identifiant de l'utilisateur courant.
     */
    public static Long getCurrentUserId() {
        return getCurrentUser().getUserId();
    }

    /**
     * Retourne l'identifiant du tenant de l'utilisateur courant.
     */
    public static Long getCurrentTenantId() {
        return getCurrentUser().getTenantId();
    }
}
