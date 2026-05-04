package com.btpfacture.service;

import com.btpfacture.dto.request.DevisLigneRequest;
import com.btpfacture.dto.request.DevisRequest;
import com.btpfacture.dto.response.DevisResponse;
import com.btpfacture.dto.response.PageResponse;
import com.btpfacture.entity.Chantier;
import com.btpfacture.entity.Devis;
import com.btpfacture.entity.DevisLigne;
import com.btpfacture.entity.Tenant;
import com.btpfacture.entity.enums.DevisStatut;
import com.btpfacture.exception.BusinessException;
import com.btpfacture.exception.ResourceNotFoundException;
import com.btpfacture.mapper.DevisMapper;
import com.btpfacture.repository.ChantierRepository;
import com.btpfacture.repository.DevisRepository;
import com.btpfacture.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Service de gestion des devis.
 * Calcule les montants HT/TVA/TTC à chaque sauvegarde.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DevisService {

    private final DevisRepository devisRepository;
    private final ChantierRepository chantierRepository;
    private final TenantRepository tenantRepository;
    private final DevisMapper devisMapper;
    private final NumeroService numeroService;

    public PageResponse<DevisResponse> findAll(Long tenantId, Pageable pageable) {
        var page = devisRepository.findAllByTenantId(tenantId, pageable);
        return PageResponse.of(page.map(devisMapper::toResponse));
    }

    public DevisResponse findById(Long devisId, Long tenantId) {
        return devisMapper.toResponse(getDevisOfTenant(devisId, tenantId));
    }

    @Transactional
    public DevisResponse create(DevisRequest request, Long tenantId) {
        Tenant tenant = tenantRepository.getReferenceById(tenantId);
        Chantier chantier = getChantierOfTenant(request.getChantierId(), tenantId);

        Devis devis = devisMapper.toEntity(request);
        devis.setTenant(tenant);
        devis.setChantier(chantier);
        devis.setStatut(DevisStatut.BROUILLON);
        devis.setNumero(numeroService.prochainNumeroDevis(tenant));

        List<DevisLigne> lignes = buildLignes(request.getLignes(), devis);
        lignes.forEach(devis::addLigne);
        calculerMontants(devis);

        return devisMapper.toResponse(devisRepository.save(devis));
    }

    @Transactional
    public DevisResponse update(Long devisId, DevisRequest request, Long tenantId) {
        Devis devis = getDevisOfTenant(devisId, tenantId);
        if (devis.getStatut() == DevisStatut.ACCEPTE || devis.getStatut() == DevisStatut.REFUSE) {
            throw new BusinessException(
                    "Impossible de modifier un devis " + devis.getStatut().name().toLowerCase() + ".");
        }

        Chantier chantier = getChantierOfTenant(request.getChantierId(), tenantId);
        devisMapper.updateEntity(request, devis);
        devis.setChantier(chantier);

        // Remplacer les lignes
        new ArrayList<>(devis.getLignes()).forEach(devis::removeLigne);
        buildLignes(request.getLignes(), devis).forEach(devis::addLigne);
        calculerMontants(devis);

        return devisMapper.toResponse(devisRepository.save(devis));
    }

    @Transactional
    public DevisResponse changerStatut(Long devisId, DevisStatut statut, Long tenantId) {
        Devis devis = getDevisOfTenant(devisId, tenantId);
        devis.setStatut(statut);
        return devisMapper.toResponse(devisRepository.save(devis));
    }

    @Transactional
    public void delete(Long devisId, Long tenantId) {
        Devis devis = getDevisOfTenant(devisId, tenantId);
        if (devis.getStatut() != DevisStatut.BROUILLON) {
            throw new BusinessException("Seuls les devis en brouillon peuvent être supprimés.");
        }
        devisRepository.delete(devis);
    }

    // ─── Helpers privés ───────────────────────────────────────────────────────

    private List<DevisLigne> buildLignes(List<DevisLigneRequest> requests, Devis devis) {
        return requests.stream()
                .map(req -> {
                    DevisLigne ligne = devisMapper.toLigneEntity(req);
                    calculerLigne(ligne);
                    return ligne;
                })
                .toList();
    }

    private void calculerLigne(DevisLigne ligne) {
        BigDecimal ht = ligne.getPrixUnitaireHt().multiply(ligne.getQuantite());
        BigDecimal tva = ht.multiply(ligne.getTauxTva().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
        ligne.setMontantHt(ht.setScale(2, RoundingMode.HALF_UP));
        ligne.setMontantTva(tva.setScale(2, RoundingMode.HALF_UP));
        ligne.setMontantTtc(ligne.getMontantHt().add(ligne.getMontantTva()));
    }

    private void calculerMontants(Devis devis) {
        BigDecimal totalHt = devis.getLignes().stream().map(DevisLigne::getMontantHt).reduce(BigDecimal.ZERO,
                BigDecimal::add);
        BigDecimal totalTva = devis.getLignes().stream().map(DevisLigne::getMontantTva).reduce(BigDecimal.ZERO,
                BigDecimal::add);

        // Appliquer remise globale sur HT
        if (devis.getRemiseGlobalePourcent() != null
                && devis.getRemiseGlobalePourcent().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal remise = totalHt
                    .multiply(
                            devis.getRemiseGlobalePourcent().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
            totalHt = totalHt.subtract(remise).setScale(2, RoundingMode.HALF_UP);
        }

        devis.setTotalHt(totalHt.setScale(2, RoundingMode.HALF_UP));
        devis.setTotalTva(totalTva.setScale(2, RoundingMode.HALF_UP));
        devis.setTotalTtc(devis.getTotalHt().add(devis.getTotalTva()));
    }

    private Devis getDevisOfTenant(Long devisId, Long tenantId) {
        Devis devis = devisRepository.findById(devisId)
                .orElseThrow(() -> new ResourceNotFoundException("Devis", "id", devisId));
        if (!devis.getTenant().getId().equals(tenantId)) {
            throw new ResourceNotFoundException("Devis", "id", devisId);
        }
        return devis;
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
