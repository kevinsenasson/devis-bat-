package com.btpfacture.dto.request;

import com.btpfacture.entity.enums.ChantierStatut;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ChantierRequest {

    @NotNull(message = "Le client est obligatoire")
    private Long clientId;

    @Size(max = 50)
    private String reference;

    @NotBlank(message = "Le libellé du chantier est obligatoire")
    @Size(max = 255)
    private String libelle;

    @Size(max = 255)
    private String adresseChantier;

    @Size(max = 100)
    private String villeChantier;

    @Size(max = 10)
    private String codePostalChantier;

    private LocalDate dateDebut;
    private LocalDate dateFinPrevue;
    private ChantierStatut statut;
    private String notes;
}
