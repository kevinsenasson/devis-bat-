package com.btpfacture.controller;

import com.btpfacture.dto.request.ClientRequest;
import com.btpfacture.dto.response.ApiResponse;
import com.btpfacture.dto.response.ClientResponse;
import com.btpfacture.dto.response.PageResponse;
import com.btpfacture.service.ClientService;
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

@Tag(name = "Clients", description = "CRUD clients (particuliers et professionnels)")
@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
@SecurityRequirement(name = "cookieAuth")
public class ClientController {

    private final ClientService clientService;

    @Operation(summary = "Lister les clients avec pagination et recherche")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ClientResponse>>> findAll(
            @RequestParam(required = false) String search,
            Pageable pageable) {

        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success(null,
                clientService.findAll(tenantId, search, pageable)));
    }

    @Operation(summary = "Récupérer un client par son identifiant")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ClientResponse>> findById(@PathVariable Long id) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success(null, clientService.findById(id, tenantId)));
    }

    @Operation(summary = "Créer un nouveau client")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ClientResponse>> create(@Valid @RequestBody ClientRequest request) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        ClientResponse created = clientService.create(request, tenantId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Client créé.", created));
    }

    @Operation(summary = "Mettre à jour un client")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ClientResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ClientRequest request) {

        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success("Client mis à jour.",
                clientService.update(id, request, tenantId)));
    }

    @Operation(summary = "Désactiver un client (soft delete)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        clientService.delete(id, tenantId);
        return ResponseEntity.ok(ApiResponse.success("Client désactivé.", null));
    }
}
