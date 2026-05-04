package com.btpfacture.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Tenant = entreprise cliente du SaaS.
 * Toutes les autres entités appartiennent à un tenant (multi-tenancy
 * row-level).
 */
@Entity
@Table(name = "tenants")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Tenant extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String nom;

    @Column(length = 14)
    private String siret;

    @Column(length = 100)
    private String rcs;

    @Column(length = 255)
    private String adresse;

    @Column(length = 100)
    private String ville;

    @Column(name = "code_postal", length = 10)
    private String codePostal;

    @Column(length = 20)
    private String telephone;

    @Column(length = 255)
    private String email;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "rib_iban", length = 34)
    private String ribIban;

    @Column(name = "rib_bic", length = 11)
    private String ribBic;

    @Column(name = "mentions_legales", columnDefinition = "TEXT")
    private String mentionsLegales;

    @Column(name = "assurance_decennale", length = 255)
    private String assuranceDecennale;

    @Column(name = "numero_rge", length = 100)
    private String numeroRge;

    @Column(name = "numero_qualibat", length = 100)
    private String numeroQualibat;

    @Column(name = "stripe_customer_id", length = 100)
    private String stripeCustomerId;

    @Column(name = "stripe_subscription_id", length = 100)
    private String stripeSubscriptionId;

    @Column(name = "plan_type", nullable = false, length = 50)
    @Builder.Default
    private String planType = "FREE";

    @Column(nullable = false)
    @Builder.Default
    private boolean actif = true;

    @Column(name = "setup_complete", nullable = false)
    @Builder.Default
    private boolean setupComplete = false;
}
