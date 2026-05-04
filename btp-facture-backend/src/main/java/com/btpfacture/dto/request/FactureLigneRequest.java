package com.btpfacture.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class FactureLigneRequest {

    @Size(max = 100)
    private String lot;

    private Integer ordre;

    @NotBlank(message = "La désignation est obligatoire")
    @Size(max = 255)
    private String designation;

    private String description;

    @Size(max = 20)
    private String unite;

    @NotNull(message = "La quantité est obligatoire")
    @DecimalMin(value = "0.001", message = "La quantité doit être supérieure à 0")
    private BigDecimal quantite;

    @NotNull(message = "Le prix unitaire HT est obligatoire")
    @DecimalMin(value = "0.0", message = "Le prix doit être positif ou nul")
    private BigDecimal prixUnitaireHt;

    @NotNull(message = "Le taux de TVA est obligatoire")
    private BigDecimal tauxTva;

    private BigDecimal remiseLignePourcent;
}
