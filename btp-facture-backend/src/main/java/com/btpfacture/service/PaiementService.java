package com.btpfacture.service;

import com.btpfacture.dto.request.PaiementRequest;
import com.btpfacture.dto.response.PaiementResponse;
import com.btpfacture.entity.Facture;
import com.btpfacture.entity.Paiement;
import com.btpfacture.entity.Tenant;
import com.btpfacture.entity.enums.FactureStatut;
import com.btpfacture.exception.BusinessException;
import com.btpfacture.exception.ResourceNotFoundException;
import com.btpfacture.repository.FactureRepository;
import com.btpfacture.repository.PaiementRepository;
import com.btpfacture.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaiementService {

    private final PaiementRepository paiementRepository;
    private final FactureRepository factureRepository;
    private final TenantRepository tenantRepository;
    private final FactureService factureService;

    public List<PaiementResponse> findByFacture(Long factureId, Long tenantId) {
        Facture facture = getFactureOfTenant(factureId, tenantId);
        return facture.getPaiements().stream()
                .map(this::buildPaiementResponse)
                .toList();
    }

    @Transactional
    public PaiementResponse enregistrer(Long factureId, PaiementRequest request, Long tenantId) {
        Facture facture = getFactureOfTenant(factureId, tenantId);

        if (facture.getStatut() == FactureStatut.PAYEE) {
            throw new BusinessException("Cette facture est déjà entièrement payée.");
        }
        if (facture.getStatut() == FactureStatut.BROUILLON) {
            throw new BusinessException("Impossible d'enregistrer un paiement sur un brouillon.");
        }

        Tenant tenant = tenantRepository.getReferenceById(tenantId);
        Paiement paiement = new Paiement();
        paiement.setTenant(tenant);
        paiement.setFacture(facture);
        paiement.setMontant(request.getMontant());
        paiement.setModePaiement(request.getModePaiement());
        paiement.setReference(request.getReference());
        paiement.setDatePaiement(request.getDatePaiement() != null ? request.getDatePaiement() : LocalDate.now());
        paiement.setNotes(request.getNotes());
        paiementRepository.save(paiement);

        // Recalcul statut facture
        factureService.mettreAJourStatutApresPaiement(factureId);

        return buildPaiementResponse(paiement);
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private PaiementResponse buildPaiementResponse(Paiement p) {
        return PaiementResponse.builder()
                .id(p.getId())
                .factureId(p.getFacture().getId())
                .montant(p.getMontant())
                .modePaiement(p.getModePaiement())
                .reference(p.getReference())
                .datePaiement(p.getDatePaiement())
                .notes(p.getNotes())
                .build();
    }

    private Facture getFactureOfTenant(Long factureId, Long tenantId) {
        Facture facture = factureRepository.findById(factureId)
                .orElseThrow(() -> new ResourceNotFoundException("Facture", "id", factureId));
        if (!facture.getTenant().getId().equals(tenantId)) {
            throw new ResourceNotFoundException("Facture", "id", factureId);
        }
        return facture;
    }
}
