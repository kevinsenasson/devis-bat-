package com.btpfacture.controller;

import com.btpfacture.dto.request.ChantierRequest;
import com.btpfacture.dto.response.ApiResponse;
import com.btpfacture.dto.response.ChantierResponse;
import com.btpfacture.dto.response.PageResponse;
import com.btpfacture.entity.enums.ChantierStatut;
import com.btpfacture.service.ChantierService;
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

@Tag(name = "Chantiers", description = "Gestion des chantiers BTP")
@RestController
@RequestMapping("/api/chantiers")
@RequiredArgsConstructor
@SecurityRequirement(name = "cookieAuth")
public class ChantierController {

    private final ChantierService chantierService;

    @Operation(summary = "Lister les chantiers (filtrable par statut)")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ChantierResponse>>> findAll(
            @RequestParam(required = false) ChantierStatut statut,
            Pageable pageable) {

        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success(null,
                chantierService.findAll(tenantId, statut, pageable)));
    }

    @Operation(summary = "Récupérer un chantier par son identifiant")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ChantierResponse>> findById(@PathVariable Long id) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success(null, chantierService.findById(id, tenantId)));
    }

    @Operation(summary = "Créer un nouveau chantier")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ChantierResponse>> create(@Valid @RequestBody ChantierRequest request) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Chantier créé.", chantierService.create(request, tenantId)));
    }

    @Operation(summary = "Mettre à jour un chantier")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ChantierResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ChantierRequest request) {

        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success("Chantier mis à jour.",
                chantierService.update(id, request, tenantId)));
    }

    @Operation(summary = "Changer le statut d'un chantier")
    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<Void>> changerStatut(
            @PathVariable Long id,
            @RequestParam ChantierStatut statut) {

        Long tenantId = SecurityUtils.getCurrentTenantId();
        chantierService.changerStatut(id, statut, tenantId);
        return ResponseEntity.ok(ApiResponse.success("Statut mis à jour.", null));
    }
}
