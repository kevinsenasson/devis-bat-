package com.btpfacture.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class ArticleResponse {
    private Long id;
    private String reference;
    private String designation;
    private String description;
    private String unite;
    private BigDecimal prixUnitaireHt;
    private BigDecimal tauxTva;
    private String categorie;
    private boolean actif;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
