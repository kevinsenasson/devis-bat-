package com.btpfacture.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Ligne d'un devis. Appartient à un lot (section).
 * Les montants sont calculés et dénormalisés pour la performance.
 */
@Entity
@Table(name = "devis_lignes")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DevisLigne {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "devis_id", nullable = false)
    private Devis devis;

    // Lot / section (ex: "Lot 1 - Maçonnerie")
    @Column(length = 100)
    private String lot;

    // Ordre d'affichage dans le lot
    @Column(nullable = false)
    @Builder.Default
    private Integer ordre = 0;

    @Column(nullable = false, length = 255)
    private String designation;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 20)
    @Builder.Default
    private String unite = "U";

    @Column(nullable = false, precision = 15, scale = 3)
    private BigDecimal quantite;

    @Column(name = "prix_unitaire_ht", nullable = false, precision = 15, scale = 4)
    private BigDecimal prixUnitaireHt;

    @Column(name = "taux_tva", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal tauxTva = new BigDecimal("20.00");

    @Column(name = "remise_ligne_pourcent", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal remiseLignePourcent = BigDecimal.ZERO;

    // Montants calculés (dénormalisés pour éviter les recalculs constants)
    @Column(name = "montant_ht", nullable = false, precision = 15, scale = 2)
    private BigDecimal montantHt;

    @Column(name = "montant_tva", nullable = false, precision = 15, scale = 2)
    private BigDecimal montantTva;

    @Column(name = "montant_ttc", nullable = false, precision = 15, scale = 2)
    private BigDecimal montantTtc;
}
