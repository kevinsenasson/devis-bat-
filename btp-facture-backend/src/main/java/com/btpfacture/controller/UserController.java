package com.btpfacture.controller;

import com.btpfacture.dto.response.ApiResponse;
import com.btpfacture.dto.response.UserResponse;
import com.btpfacture.service.UserService;
import com.btpfacture.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Utilisateurs", description = "Gestion des utilisateurs du tenant")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "cookieAuth")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Lister tous les utilisateurs actifs du tenant")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> findAll() {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success(null, userService.findAllByTenant(tenantId)));
    }

    @Operation(summary = "Récupérer un utilisateur par son identifiant")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> findById(@PathVariable Long id) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.success(null, userService.findById(id, tenantId)));
    }

    @Operation(summary = "Désactiver un utilisateur")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> desactiver(@PathVariable Long id) {
        Long tenantId = SecurityUtils.getCurrentTenantId();
        userService.desactiverUtilisateur(id, tenantId);
        return ResponseEntity.ok(ApiResponse.success("Utilisateur désactivé.", null));
    }
}
