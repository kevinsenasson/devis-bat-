package com.btpfacture.dto.request;

import com.btpfacture.entity.enums.FactureType;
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
public class FactureRequest {

    // Devis source (facultatif : peut créer une facture sans devis)
    private Long devisId;
    private Long chantierId;

    private FactureType typeFacture;

    // Pour les acomptes et situations : ex. 30.00 pour 30%
    private BigDecimal pourcentageAcompte;

    @NotNull(message = "La date d'émission est obligatoire")
    private LocalDate dateEmission;

    private LocalDate dateEcheance;

    private String notes;
    private String conditionsPaiement;

    // Lignes manuelles (facultatif si transformé depuis un devis)
    @Valid
    @Size(min = 1, message = "Une facture doit contenir au moins une ligne")
    private List<FactureLigneRequest> lignes;
}
