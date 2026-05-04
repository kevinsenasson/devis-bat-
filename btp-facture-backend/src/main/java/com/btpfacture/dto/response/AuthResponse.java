package com.btpfacture.dto.response;

import com.btpfacture.entity.enums.UserRole;
import lombok.Builder;
import lombok.Getter;

/**
 * Réponse d'authentification.
 * Ne contient PAS les tokens (ils sont dans les cookies HttpOnly).
 * Contient uniquement les informations utilisateur nécessaires au frontend.
 */
@Getter
@Builder
public class AuthResponse {

    private Long userId;
    private String email;
    private String prenom;
    private String nom;
    private UserRole role;
    private Long tenantId;
    private String tenantNom;
    private boolean setupComplete;
}
