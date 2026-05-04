package com.btpfacture.repository;

import com.btpfacture.entity.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    List<Paiement> findAllByFactureIdAndTenantId(Long factureId, Long tenantId);

    // Total des paiements reçus pour une facture
    @Query("SELECT COALESCE(SUM(p.montant), 0) FROM Paiement p WHERE p.facture.id = :factureId")
    Optional<BigDecimal> sumMontantByFactureId(Long factureId);
}
