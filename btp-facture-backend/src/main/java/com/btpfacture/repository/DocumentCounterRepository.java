package com.btpfacture.repository;

import com.btpfacture.entity.DocumentCounter;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DocumentCounterRepository extends JpaRepository<DocumentCounter, Long> {

    // Verrou pessimiste pour éviter les doublons de numéros en cas de requêtes
    // concurrentes
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT dc FROM DocumentCounter dc WHERE dc.tenant.id = :tenantId" +
            " AND dc.typeDocument = :typeDocument AND dc.annee = :annee")
    Optional<DocumentCounter> findAndLockByTenantIdAndTypeDocumentAndAnnee(
            Long tenantId, String typeDocument, Integer annee);
}
