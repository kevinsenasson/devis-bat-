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
public class ArticleRequest {

    @Size(max = 50)
    private String reference;

    @NotBlank(message = "La désignation est obligatoire")
    @Size(max = 255)
    private String designation;

    private String description;

    @NotBlank(message = "L'unité est obligatoire")
    @Size(max = 20)
    private String unite;

    @NotNull(message = "Le prix unitaire HT est obligatoire")
    @DecimalMin(value = "0.0", message = "Le prix doit être positif ou nul")
    private BigDecimal prixUnitaireHt;

    @NotNull(message = "Le taux de TVA est obligatoire")
    private BigDecimal tauxTva;

    @Size(max = 100)
    private String categorie;
}
