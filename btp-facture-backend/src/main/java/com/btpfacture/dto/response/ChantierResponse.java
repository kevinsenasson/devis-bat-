package com.btpfacture.dto.response;

import com.btpfacture.entity.enums.ChantierStatut;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
public class ChantierResponse {
    private Long id;
    private Long clientId;
    private String clientNomComplet;
    private String reference;
    private String libelle;
    private String adresseChantier;
    private String villeChantier;
    private String codePostalChantier;
    private LocalDate dateDebut;
    private LocalDate dateFinPrevue;
    private LocalDate dateFinReelle;
    private ChantierStatut statut;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
