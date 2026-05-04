package com.btpfacture.service;

import com.btpfacture.dto.request.FactureLigneRequest;
import com.btpfacture.dto.request.FactureRequest;
import com.btpfacture.dto.response.FactureResponse;
import com.btpfacture.dto.response.PageResponse;
import com.btpfacture.entity.*;
import com.btpfacture.entity.enums.FactureStatut;
import com.btpfacture.exception.BusinessException;
import com.btpfacture.exception.ResourceNotFoundException;
import com.btpfacture.mapper.FactureMapper;
import com.btpfacture.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FactureService {

    private final FactureRepository factureRepository;
    private final DevisRepository devisRepository;
    private final ChantierRepository chantierRepository;
    private final TenantRepository tenantRepository;
    private final PaiementRepository paiementRepository;
    private final FactureMapper factureMapper;
    private final NumeroService numeroService;

    public PageResponse<FactureResponse> findAll(Long tenantId, Pageable pageable) {
        var page = factureRepository.findAllByTenantId(tenantId, pageable);
        return PageResponse.of(page.map(factureMapper::toResponse));
    }

    public FactureResponse findById(Long factureId, Long tenantId) {
        return factureMapper.toResponse(getFactureOfTenant(factureId, tenantId));
    }

    @Transactional
    public FactureResponse create(FactureRequest request, Long tenantId) {
        Tenant tenant = tenantRepository.getReferenceById(tenantId);
        Chantier chantier = getChantierOfTenant(request.getChantierId(), tenantId);

        Facture facture = factureMapper.toEntity(request);
        facture.setTenant(tenant);
        facture.setChantier(chantier);
        facture.setStatut(FactureStatut.BROUILLON);
        facture.setNumero(numeroService.prochainNumeroFacture(tenant));

        if (request.getDevisId() != null) {
            Devis devis = devisRepository.findById(request.getDevisId())
                    .orElseThrow(() -> new ResourceNotFoundException("Devis", "id", request.getDevisId()));
            if (!devis.getTenant().getId().equals(tenantId)) {
                throw new ResourceNotFoundException("Devis", "id", request.getDevisId());
            }
            facture.setDevis(devis);
        }

        buildLignes(request.getLignes(), facture).forEach(facture.getLignes()::add);
        calculerMontants(facture);

        return factureMapper.toResponse(factureRepository.save(facture));
    }

    @Transactional
    public FactureResponse update(Long factureId, FactureRequest request, Long tenantId) {
        Facture facture = getFactureOfTenant(factureId, tenantId);
        if (facture.getStatut() != FactureStatut.BROUILLON) {
            throw new BusinessException("Seules les factures en brouillon peuvent être modifiées.");
        }

        factureMapper.updateEntity(request, facture);

        new ArrayList<>(facture.getLignes()).clear();
        buildLignes(request.getLignes(), facture).forEach(facture.getLignes()::add);
        calculerMontants(facture);

        return factureMapper.toResponse(factureRepository.save(facture));
    }

    @Transactional
    public FactureResponse emettre(Long factureId, Long tenantId) {
        Facture facture = getFactureOfTenant(factureId, tenantId);
        if (facture.getStatut() != FactureStatut.BROUILLON) {
            throw new BusinessException("Seules les factures en brouillon peuvent être émises.");
        }
        facture.setStatut(FactureStatut.EMISE);
        return factureMapper.toResponse(factureRepository.save(facture));
    }

    /**
     * Met à jour le statut de la facture selon les paiements reçus.
     * Appelé depuis PaiementService après chaque paiement.
     */
    @Transactional
    public void mettreAJourStatutApresPaiement(Long factureId) {
        Facture facture = factureRepository.findById(factureId)
                .orElseThrow(() -> new ResourceNotFoundException("Facture", "id", factureId));

        BigDecimal totalPaye = paiementRepository.sumMontantByFactureId(factureId)
                .orElse(BigDecimal.ZERO);

        if (totalPaye.compareTo(facture.getTotalTtc()) >= 0) {
            facture.setStatut(FactureStatut.PAYEE);
        } else if (totalPaye.compareTo(BigDecimal.ZERO) > 0) {
            facture.setStatut(FactureStatut.PARTIELLEMENT_PAYEE);
        }

        factureRepository.save(facture);
    }

    // ─── Helpers privés ───────────────────────────────────────────────────────

    private List<FactureLigne> buildLignes(List<FactureLigneRequest> requests, Facture facture) {
        return requests.stream()
                .map(req -> {
                    FactureLigne ligne = factureMapper.toLigneEntity(req);
                    ligne.setFacture(facture);
                    calculerLigne(ligne);
                    return ligne;
                })
                .toList();
    }

    private void calculerLigne(FactureLigne ligne) {
        BigDecimal ht = ligne.getPrixUnitaireHt().multiply(ligne.getQuantite());
        BigDecimal tva = ht.multiply(ligne.getTauxTva().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
        ligne.setMontantHt(ht.setScale(2, RoundingMode.HALF_UP));
        ligne.setMontantTva(tva.setScale(2, RoundingMode.HALF_UP));
        ligne.setMontantTtc(ligne.getMontantHt().add(ligne.getMontantTva()));
    }

    private void calculerMontants(Facture facture) {
        BigDecimal totalHt = facture.getLignes().stream().map(FactureLigne::getMontantHt).reduce(BigDecimal.ZERO,
                BigDecimal::add);
        BigDecimal totalTva = facture.getLignes().stream().map(FactureLigne::getMontantTva).reduce(BigDecimal.ZERO,
                BigDecimal::add);
        facture.setTotalHt(totalHt.setScale(2, RoundingMode.HALF_UP));
        facture.setTotalTva(totalTva.setScale(2, RoundingMode.HALF_UP));
        facture.setTotalTtc(facture.getTotalHt().add(facture.getTotalTva()));
    }

    private Facture getFactureOfTenant(Long factureId, Long tenantId) {
        Facture facture = factureRepository.findById(factureId)
                .orElseThrow(() -> new ResourceNotFoundException("Facture", "id", factureId));
        if (!facture.getTenant().getId().equals(tenantId)) {
            throw new ResourceNotFoundException("Facture", "id", factureId);
        }
        return facture;
    }

    private Chantier getChantierOfTenant(Long chantierId, Long tenantId) {
        Chantier chantier = chantierRepository.findById(chantierId)
                .orElseThrow(() -> new ResourceNotFoundException("Chantier", "id", chantierId));
        if (!chantier.getTenant().getId().equals(tenantId)) {
            throw new ResourceNotFoundException("Chantier", "id", chantierId);
        }
        return chantier;
    }
}
