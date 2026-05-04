package com.btpfacture.dto.response;

import com.btpfacture.entity.enums.ModePaiement;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
public class PaiementResponse {
    private Long id;
    private Long factureId;
    private String factureNumero;
    private LocalDate datePaiement;
    private BigDecimal montant;
    private ModePaiement modePaiement;
    private String reference;
    private String notes;
    private LocalDateTime createdAt;
}
