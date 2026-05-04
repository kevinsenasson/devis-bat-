package com.btpfacture.repository;

import com.btpfacture.entity.Devis;
import com.btpfacture.entity.enums.DevisStatut;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DevisRepository extends JpaRepository<Devis, Long> {

    Page<Devis> findAllByTenantId(Long tenantId, Pageable pageable);

    Page<Devis> findAllByTenantIdAndStatut(Long tenantId, DevisStatut statut, Pageable pageable);

    Optional<Devis> findByIdAndTenantId(Long id, Long tenantId);

    boolean existsByNumeroAndTenantId(String numero, Long tenantId);

    // Devis expirés à mettre à jour (statut ENVOYE et date validité dépassée)
    @Query("SELECT d FROM Devis d WHERE d.tenant.id = :tenantId" +
            " AND d.statut = 'ENVOYE' AND d.dateValidite < :today")
    List<Devis> findDevisExpires(Long tenantId, LocalDate today);

    long countByTenantIdAndStatut(Long tenantId, DevisStatut statut);
}
