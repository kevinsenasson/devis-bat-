package com.btpfacture.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class FactureLigneResponse {
    private Long id;
    private String lot;
    private Integer ordre;
    private String designation;
    private String description;
    private String unite;
    private BigDecimal quantite;
    private BigDecimal prixUnitaireHt;
    private BigDecimal tauxTva;
    private BigDecimal remiseLignePourcent;
    private BigDecimal montantHt;
    private BigDecimal montantTva;
    private BigDecimal montantTtc;
}
