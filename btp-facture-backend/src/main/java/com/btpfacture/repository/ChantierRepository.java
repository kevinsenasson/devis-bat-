package com.btpfacture.repository;

import com.btpfacture.entity.Chantier;
import com.btpfacture.entity.enums.ChantierStatut;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChantierRepository extends JpaRepository<Chantier, Long> {

    Page<Chantier> findAllByTenantId(Long tenantId, Pageable pageable);

    Page<Chantier> findAllByTenantIdAndStatut(Long tenantId, ChantierStatut statut, Pageable pageable);

    Optional<Chantier> findByIdAndTenantId(Long id, Long tenantId);

    boolean existsByIdAndTenantId(Long id, Long tenantId);

    List<Chantier> findAllByClientIdAndTenantId(Long clientId, Long tenantId);

    long countByTenantIdAndStatut(Long tenantId, ChantierStatut statut);
}
