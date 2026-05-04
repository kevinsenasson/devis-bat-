package com.btpfacture.entity;

import com.btpfacture.entity.enums.DevisStatut;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Devis BTP. Structuré en lots et lignes.
 * Numérotation automatique : DEV-2026-0001
 */
@Entity
@Table(name = "devis")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Devis extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chantier_id")
    private Chantier chantier;

    // Ex: DEV-2026-0001
    @Column(nullable = false, length = 30)
    private String numero;

    @Column(length = 255)
    private String objet;

    @Column(name = "date_emission", nullable = false)
    private LocalDate dateEmission;

    @Column(name = "date_validite")
    private LocalDate dateValidite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private DevisStatut statut = DevisStatut.BROUILLON;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "conditions_paiement", columnDefinition = "TEXT")
    private String conditionsPaiement;

    @Column(name = "remise_globale_pourcent", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal remiseGlobalePourcent = BigDecimal.ZERO;

    @Column(name = "total_ht", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal totalHt = BigDecimal.ZERO;

    @Column(name = "total_tva", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal totalTva = BigDecimal.ZERO;

    @Column(name = "total_ttc", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal totalTtc = BigDecimal.ZERO;

    @Column(name = "pdf_url", length = 500)
    private String pdfUrl;

    @Column(name = "yousign_signature_request_id", length = 255)
    private String yousignSignatureRequestId;

    @Column(name = "date_signature")
    private LocalDateTime dateSignature;

    @OneToMany(mappedBy = "devis", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("lot ASC, ordre ASC")
    @Builder.Default
    private List<DevisLigne> lignes = new ArrayList<>();

    public void addLigne(DevisLigne ligne) {
        lignes.add(ligne);
        ligne.setDevis(this);
    }

    public void removeLigne(DevisLigne ligne) {
        lignes.remove(ligne);
        ligne.setDevis(null);
    }
}
