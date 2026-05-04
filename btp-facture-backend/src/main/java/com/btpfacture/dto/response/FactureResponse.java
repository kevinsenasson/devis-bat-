package com.btpfacture.dto.response;

import com.btpfacture.entity.enums.FactureStatut;
import com.btpfacture.entity.enums.FactureType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class FactureResponse {
    private Long id;
    private Long devisId;
    private String devisNumero;
    private Long chantierId;
    private String chantierLibelle;
    private String clientNomComplet;
    private String numero;
    private FactureType typeFacture;
    private BigDecimal pourcentageAcompte;
    private LocalDate dateEmission;
    private LocalDate dateEcheance;
    private FactureStatut statut;
    private String notes;
    private String conditionsPaiement;
    private BigDecimal totalHt;
    private BigDecimal totalTva;
    private BigDecimal totalTtc;
    private BigDecimal montantDejaRegle;
    private BigDecimal soldeRestant;
    private String pdfUrl;
    private List<FactureLigneResponse> lignes;
    private List<PaiementResponse> paiements;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
