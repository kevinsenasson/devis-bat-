package com.btpfacture.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Article du catalogue d'une entreprise BTP.
 * Sert de base pour les lignes de devis et de facture.
 */
@Entity
@Table(name = "articles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Article extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @Column(length = 50)
    private String reference;

    @Column(nullable = false, length = 255)
    private String designation;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Unité : U, M2, ML, H, FORFAIT, KG, T...
    @Column(nullable = false, length = 20)
    @Builder.Default
    private String unite = "U";

    @Column(name = "prix_unitaire_ht", nullable = false, precision = 15, scale = 4)
    private BigDecimal prixUnitaireHt;

    // Taux TVA BTP France : 5.5 (travaux éco-énergie), 10 (rénovation logement >2
    // ans), 20 (neuf)
    @Column(name = "taux_tva", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal tauxTva = new BigDecimal("20.00");

    @Column(length = 100)
    private String categorie;

    @Column(nullable = false)
    @Builder.Default
    private boolean actif = true;
}
