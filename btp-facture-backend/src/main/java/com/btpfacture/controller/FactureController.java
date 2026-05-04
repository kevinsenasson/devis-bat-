package com.btpfacture.controller;

import com.btpfacture.dto.request.FactureRequest;
import com.btpfacture.dto.request.PaiementRequest;
import com.btpfacture.dto.response.ApiResponse;
import com.btpfacture.dto.response.FactureResponse;
import com.btpfacture.dto.response.PageResponse;
import com.btpfacture.dto.response.PaiementResponse;
import com.btpfacture.service.FactureService;
import com.btpfacture.service.PaiementService;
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

import java.util.List;

@Tag(name = "Factures", description = "Gestion des factures et paiements")
@RestController
@RequestMapping("/api/factures")
@RequiredArgsConstructor
@SecurityRequirement(name = "cookieAuth")
public class FactureController {

    private final FactureService factureService;
    private final PaiementService paiementService;

    @Operation(summary = "Lister les factures avec pagination")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<FactureResponse>>> findAll(Pageable pageable) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success(null, factureService.findAll(tenantId, pageable)));
    }

    @Operation(summary = "Récupérer une facture par son identifiant")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FactureResponse>> findById(@PathVariable Long id) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success(null, factureService.findById(id, tenantId)));
    }

    @Operation(summary = "Créer une nouvelle facture")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<FactureResponse>> create(@Valid @RequestBody FactureRequest request) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Facture créée.", factureService.create(request, tenantId)));
    }

    @Operation(summary = "Mettre à jour une facture (brouillon uniquement)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<FactureResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody FactureRequest request) {

        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success("Facture mise à jour.",
                factureService.update(id, request, tenantId)));
    }

    @Operation(summary = "Émettre une facture (brouillon → émise)")
    @PostMapping("/{id}/emettre")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<FactureResponse>> emettre(@PathVariable Long id) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success("Facture émise.",
                factureService.emettre(id, tenantId)));
    }

    // ─── Paiements ────────────────────────────────────────────────────────────

    @Operation(summary = "Lister les paiements d'une facture")
    @GetMapping("/{id}/paiements")
    public ResponseEntity<ApiResponse<List<PaiementResponse>>> findPaiements(@PathVariable Long id) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success(null,
                paiementService.findByFacture(id, tenantId)));
    }

    @Operation(summary = "Enregistrer un paiement sur une facture")
    @PostMapping("/{id}/paiements")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<PaiementResponse>> enregistrerPaiement(
            @PathVariable Long id,
            @Valid @RequestBody PaiementRequest request) {

        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Paiement enregistré.",
                        paiementService.enregistrer(id, request, tenantId)));
    }
}
