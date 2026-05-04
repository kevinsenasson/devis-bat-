package com.btpfacture.entity;

import com.btpfacture.entity.enums.AuthProvider;
import com.btpfacture.entity.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;

/**
 * Utilisateur de l'application. Appartient à un tenant.
 * Peut être créé via formulaire (LOCAL) ou via Google OAuth2.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    // Null pour les comptes OAuth2 (pas de mot de passe local)
    @Column(length = 255)
    private String password;

    @Column(nullable = false, length = 100)
    private String prenom;

    @Column(nullable = false, length = 100)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(name = "auth_provider", nullable = false, length = 20)
    private AuthProvider authProvider;

    // ID retourné par le provider OAuth2 (Google sub)
    @Column(name = "provider_id", length = 255)
    private String providerId;

    @Column(nullable = false)
    @Builder.Default
    private boolean actif = true;
}
