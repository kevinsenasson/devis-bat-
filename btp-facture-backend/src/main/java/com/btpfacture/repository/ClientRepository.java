package com.btpfacture.repository;

import com.btpfacture.entity.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

    Page<Client> findAllByTenantIdAndActifTrue(Long tenantId, Pageable pageable);

    Optional<Client> findByIdAndTenantId(Long id, Long tenantId);

    boolean existsByIdAndTenantId(Long id, Long tenantId);

    @Query("SELECT c FROM Client c WHERE c.tenant.id = :tenantId AND c.actif = true" +
            " AND (LOWER(c.nom) LIKE LOWER(CONCAT('%', :search, '%'))" +
            " OR LOWER(c.prenom) LIKE LOWER(CONCAT('%', :search, '%'))" +
            " OR LOWER(c.raisonSociale) LIKE LOWER(CONCAT('%', :search, '%'))" +
            " OR LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Client> searchByTenantId(Long tenantId, String search, Pageable pageable);

    List<Client> findAllByTenantIdAndActifTrue(Long tenantId);
}
