package com.btpfacture.controller;

import com.btpfacture.dto.request.DevisRequest;
import com.btpfacture.dto.response.ApiResponse;
import com.btpfacture.dto.response.DevisResponse;
import com.btpfacture.dto.response.PageResponse;
import com.btpfacture.entity.enums.DevisStatut;
import com.btpfacture.service.DevisService;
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

@Tag(name = "Devis", description = "Gestion des devis BTP")
@RestController
@RequestMapping("/api/devis")
@RequiredArgsConstructor
@SecurityRequirement(name = "cookieAuth")
public class DevisController {

    private final DevisService devisService;

    @Operation(summary = "Lister les devis avec pagination")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<DevisResponse>>> findAll(Pageable pageable) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success(null, devisService.findAll(tenantId, pageable)));
    }

    @Operation(summary = "Récupérer un devis par son identifiant")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DevisResponse>> findById(@PathVariable Long id) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success(null, devisService.findById(id, tenantId)));
    }

    @Operation(summary = "Créer un nouveau devis")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<DevisResponse>> create(@Valid @RequestBody DevisRequest request) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Devis créé.", devisService.create(request, tenantId)));
    }

    @Operation(summary = "Mettre à jour un devis (brouillon uniquement)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<DevisResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody DevisRequest request) {

        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success("Devis mis à jour.",
                devisService.update(id, request, tenantId)));
    }

    @Operation(summary = "Changer le statut d'un devis (ex: ENVOYE, ACCEPTE, REFUSE)")
    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<DevisResponse>> changerStatut(
            @PathVariable Long id,
            @RequestParam DevisStatut statut) {

        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success("Statut mis à jour.",
                devisService.changerStatut(id, statut, tenantId)));
    }

    @Operation(summary = "Supprimer un devis (brouillon uniquement)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        devisService.delete(id, tenantId);
        return ResponseEntity.ok(ApiResponse.success("Devis supprimé.", null));
    }
}
