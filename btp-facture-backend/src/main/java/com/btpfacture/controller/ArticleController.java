package com.btpfacture.controller;

import com.btpfacture.dto.request.ArticleRequest;
import com.btpfacture.dto.response.ApiResponse;
import com.btpfacture.dto.response.ArticleResponse;
import com.btpfacture.dto.response.PageResponse;
import com.btpfacture.service.ArticleService;
import com.btpfacture.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Articles", description = "Catalogue d'articles et prestations")
@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
@SecurityRequirement(name = "cookieAuth")
public class ArticleController {

    private final ArticleService articleService;

    @Operation(summary = "Lister les articles du catalogue")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ArticleResponse>>> findAll(
            @RequestParam(required = false) String search,
            Pageable pageable) {

        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success(null,
                articleService.findAll(tenantId, search, pageable)));
    }

    @Operation(summary = "Récupérer un article par son identifiant")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ArticleResponse>> findById(@PathVariable Long id) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success(null, articleService.findById(id, tenantId)));
    }

    @Operation(summary = "Créer un article dans le catalogue")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ArticleResponse>> create(@Valid @RequestBody ArticleRequest request) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Article créé.", articleService.create(request, tenantId)));
    }

    @Operation(summary = "Mettre à jour un article")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ArticleResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ArticleRequest request) {

        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success("Article mis à jour.",
                articleService.update(id, request, tenantId)));
    }

    @Operation(summary = "Archiver un article (soft delete)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        articleService.delete(id, tenantId);
        return ResponseEntity.ok(ApiResponse.success("Article archivé.", null));
    }
}
