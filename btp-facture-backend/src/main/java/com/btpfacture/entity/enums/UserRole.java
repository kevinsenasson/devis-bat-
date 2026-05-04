package com.btpfacture.entity.enums;

public enum UserRole {
    ROLE_ADMIN, // Accès total : créer, modifier, supprimer tout
    ROLE_MANAGER, // Créer et modifier, sans droit de suppression
    ROLE_VIEWER // Lecture seule
}
