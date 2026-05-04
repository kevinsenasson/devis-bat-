package com.btpfacture.service;

import com.btpfacture.entity.DocumentCounter;
import com.btpfacture.entity.Tenant;
import com.btpfacture.repository.DocumentCounterRepository;
import com.btpfacture.util.NumeroGeneratorUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Génère les numéros séquentiels de documents (devis / factures).
 * Utilise un verrou pessimiste sur DocumentCounter pour éviter les doublons
 * en environnement concurrent.
 */
@Service
@RequiredArgsConstructor
public class NumeroService {

    private final DocumentCounterRepository documentCounterRepository;

    /**
     * Génère et retourne le prochain numéro de devis pour le tenant courant.
     * Ex: DEV-2026-0001
     */
    @Transactional
    public String prochainNumeroDevis(Tenant tenant) {
        return prochainNumero(tenant, NumeroGeneratorUtils.PREFIX_DEVIS);
    }

    /**
     * Génère et retourne le prochain numéro de facture pour le tenant courant.
     * Ex: FAC-2026-0001
     */
    @Transactional
    public String prochainNumeroFacture(Tenant tenant) {
        return prochainNumero(tenant, NumeroGeneratorUtils.PREFIX_FACTURE);
    }

    // ─── Privé ────────────────────────────────────────────────────────────────

    private String prochainNumero(Tenant tenant, String prefix) {
        int annee = LocalDate.now().getYear();

        DocumentCounter counter = documentCounterRepository
                .findAndLockByTenantIdAndTypeDocumentAndAnnee(tenant.getId(), prefix, annee)
                .orElseGet(() -> {
                    DocumentCounter newCounter = new DocumentCounter();
                    newCounter.setTenant(tenant);
                    newCounter.setTypeDocument(prefix);
                    newCounter.setAnnee(annee);
                    newCounter.setCompteur(0);
                    return newCounter;
                });

        counter.setCompteur(counter.getCompteur() + 1);
        documentCounterRepository.save(counter);

        return NumeroGeneratorUtils.format(prefix, annee, counter.getCompteur());
    }
}
