package com.btpfacture.repository;

import com.btpfacture.entity.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    Page<Article> findAllByTenantIdAndActifTrue(Long tenantId, Pageable pageable);

    Optional<Article> findByIdAndTenantId(Long id, Long tenantId);

    boolean existsByIdAndTenantId(Long id, Long tenantId);

    @Query("SELECT a FROM Article a WHERE a.tenant.id = :tenantId AND a.actif = true" +
            " AND (LOWER(a.designation) LIKE LOWER(CONCAT('%', :search, '%'))" +
            " OR LOWER(a.reference) LIKE LOWER(CONCAT('%', :search, '%'))" +
            " OR LOWER(a.categorie) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Article> searchByTenantId(Long tenantId, String search, Pageable pageable);
}
