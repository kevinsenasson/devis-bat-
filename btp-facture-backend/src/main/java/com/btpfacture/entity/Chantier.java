package com.btpfacture.entity;

import com.btpfacture.entity.enums.ChantierStatut;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * Chantier = projet de travaux associé à un client.
 * L'adresse du chantier peut différer de l'adresse de facturation du client.
 */
@Entity
@Table(name = "chantiers")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Chantier extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(length = 50)
    private String reference;

    @Column(nullable = false, length = 255)
    private String libelle;

    @Column(name = "adresse_chantier", length = 255)
    private String adresseChantier;

    @Column(name = "ville_chantier", length = 100)
    private String villeChantier;

    @Column(name = "code_postal_chantier", length = 10)
    private String codePostalChantier;

    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @Column(name = "date_fin_prevue")
    private LocalDate dateFinPrevue;

    @Column(name = "date_fin_reelle")
    private LocalDate dateFinReelle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    @Builder.Default
    private ChantierStatut statut = ChantierStatut.EN_PREPARATION;

    @Column(columnDefinition = "TEXT")
    private String notes;
}
