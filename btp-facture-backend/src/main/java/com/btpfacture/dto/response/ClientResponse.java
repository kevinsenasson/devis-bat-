package com.btpfacture.dto.response;

import com.btpfacture.entity.enums.TypeClient;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ClientResponse {
    private Long id;
    private TypeClient typeClient;
    private String prenom;
    private String nom;
    private String raisonSociale;
    private String siret;
    private String adresse;
    private String ville;
    private String codePostal;
    private String telephone;
    private String email;
    private String notes;
    private boolean actif;
    private String nomComplet;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
