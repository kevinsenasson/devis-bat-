package com.btpfacture.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class DevisRequest {

    @NotNull(message = "Le chantier est obligatoire")
    private Long chantierId;

    @Size(max = 255)
    private String objet;

    @NotNull(message = "La date d'émission est obligatoire")
    private LocalDate dateEmission;

    private LocalDate dateValidite;

    private String notes;
    private String conditionsPaiement;

    private BigDecimal remiseGlobalePourcent;

    @Valid
    @NotNull(message = "Au moins une ligne est obligatoire")
    @Size(min = 1, message = "Un devis doit contenir au moins une ligne")
    private List<DevisLigneRequest> lignes;
}
