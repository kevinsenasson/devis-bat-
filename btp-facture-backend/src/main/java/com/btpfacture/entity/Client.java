package com.btpfacture.entity;

import com.btpfacture.entity.enums.TypeClient;
import jakarta.persistence.*;
import lombok.*;

/**
 * Client d'une entreprise BTP.
 * Peut être un particulier (prénom/nom) ou un professionnel (raison
 * sociale/SIRET).
 */
@Entity
@Table(name = "clients")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Client extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_client", nullable = false, length = 20)
    private TypeClient typeClient;

    // Champs particulier
    @Column(length = 100)
    private String prenom;

    @Column(length = 100)
    private String nom;

    // Champs professionnel
    @Column(name = "raison_sociale", length = 200)
    private String raisonSociale;

    @Column(length = 14)
    private String siret;

    // Champs communs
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

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(nullable = false)
    @Builder.Default
    private boolean actif = true;

    /**
     * Retourne le nom d'affichage du client selon son type.
     */
    @Transient
    public String getNomComplet() {
        if (typeClient == TypeClient.PROFESSIONNEL) {
            return raisonSociale;
        }
        return (prenom != null ? prenom + " " : "") + (nom != null ? nom : "");
    }
}
