package com.btpfacture.dto.response;

import com.btpfacture.entity.enums.DevisStatut;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class DevisResponse {
    private Long id;
    private Long chantierId;
    private String chantierLibelle;
    private String clientNomComplet;
    private String numero;
    private String objet;
    private LocalDate dateEmission;
    private LocalDate dateValidite;
    private DevisStatut statut;
    private String notes;
    private String conditionsPaiement;
    private BigDecimal remiseGlobalePourcent;
    private BigDecimal totalHt;
    private BigDecimal totalTva;
    private BigDecimal totalTtc;
    private String pdfUrl;
    private LocalDateTime dateSignature;
    private List<DevisLigneResponse> lignes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
