package com.btpfacture.repository;

import com.btpfacture.entity.Facture;
import com.btpfacture.entity.enums.FactureStatut;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FactureRepository extends JpaRepository<Facture, Long> {

    Page<Facture> findAllByTenantId(Long tenantId, Pageable pageable);

    Page<Facture> findAllByTenantIdAndStatut(Long tenantId, FactureStatut statut, Pageable pageable);

    Optional<Facture> findByIdAndTenantId(Long id, Long tenantId);

    List<Facture> findAllByDevisIdAndTenantId(Long devisId, Long tenantId);

    // Factures en retard : émises, non entièrement payées, dont l'échéance est
    // dépassée
    @Query("SELECT f FROM Facture f WHERE f.tenant.id = :tenantId" +
            " AND f.statut IN ('EMISE', 'PARTIELLEMENT_PAYEE') AND f.dateEcheance < :today")
    List<Facture> findFacturesEnRetard(Long tenantId, LocalDate today);

    // CA total sur une période
    @Query("SELECT COALESCE(SUM(f.totalTtc), 0) FROM Facture f WHERE f.tenant.id = :tenantId" +
            " AND f.statut IN ('EMISE', 'PARTIELLEMENT_PAYEE', 'PAYEE')" +
            " AND f.dateEmission BETWEEN :debut AND :fin")
    java.math.BigDecimal sumCaPeriode(Long tenantId, LocalDate debut, LocalDate fin);

    // Total impayés
    @Query("SELECT COALESCE(SUM(f.soldeRestant), 0) FROM Facture f WHERE f.tenant.id = :tenantId" +
            " AND f.statut IN ('EMISE', 'PARTIELLEMENT_PAYEE', 'EN_RETARD')")
    java.math.BigDecimal sumImpayes(Long tenantId);
}
