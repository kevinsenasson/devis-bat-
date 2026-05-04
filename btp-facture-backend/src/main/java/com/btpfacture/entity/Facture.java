package com.btpfacture.entity;

import com.btpfacture.entity.enums.FactureStatut;
import com.btpfacture.entity.enums.FactureType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Facture BTP. Peut être créée depuis un devis ou indépendamment.
 * Supporte les types : classique, acompte, situation, solde, avoir.
 * Numérotation automatique : FAC-2026-0001
 */
@Entity
@Table(name = "factures")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Facture extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    // Devis d'origine (null si facture sans devis)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "devis_id")
    private Devis devis;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chantier_id")
    private Chantier chantier;

    // Ex: FAC-2026-0001
    @Column(nullable = false, length = 30)
    private String numero;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_facture", nullable = false, length = 30)
    @Builder.Default
    private FactureType typeFacture = FactureType.CLASSIQUE;

    // Pour ACOMPTE et SITUATION : pourcentage du total devis
    @Column(name = "pourcentage_acompte", precision = 5, scale = 2)
    private BigDecimal pourcentageAcompte;

    @Column(name = "date_emission", nullable = false)
    private LocalDate dateEmission;

    @Column(name = "date_echeance")
    private LocalDate dateEcheance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private FactureStatut statut = FactureStatut.BROUILLON;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "conditions_paiement", columnDefinition = "TEXT")
    private String conditionsPaiement;

    @Column(name = "total_ht", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal totalHt = BigDecimal.ZERO;

    @Column(name = "total_tva", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal totalTva = BigDecimal.ZERO;

    @Column(name = "total_ttc", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal totalTtc = BigDecimal.ZERO;

    @Column(name = "montant_deja_regle", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal montantDejaRegle = BigDecimal.ZERO;

    @Column(name = "solde_restant", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal soldeRestant = BigDecimal.ZERO;

    @Column(name = "pdf_url", length = 500)
    private String pdfUrl;

    @Column(name = "yousign_signature_request_id", length = 255)
    private String yousignSignatureRequestId;

    @OneToMany(mappedBy = "facture", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("lot ASC, ordre ASC")
    @Builder.Default
    private List<FactureLigne> lignes = new ArrayList<>();

    @OneToMany(mappedBy = "facture", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Paiement> paiements = new ArrayList<>();

    public void addLigne(FactureLigne ligne) {
        lignes.add(ligne);
        ligne.setFacture(this);
    }
}
