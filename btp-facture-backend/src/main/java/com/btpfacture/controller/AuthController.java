package com.btpfacture.controller;

import com.btpfacture.dto.request.LoginRequest;
import com.btpfacture.dto.request.RegisterRequest;
import com.btpfacture.dto.response.ApiResponse;
import com.btpfacture.dto.response.AuthResponse;
import com.btpfacture.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "Authentification", description = "Inscription, connexion, refresh token, déconnexion")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Créer un compte et un espace entreprise")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletResponse response) {

        AuthResponse auth = authService.register(request, response);
        return ResponseEntity.ok(ApiResponse.success("Compte créé avec succès.", auth));
    }

    @Operation(summary = "Se connecter avec email + mot de passe")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response) {

        AuthResponse auth = authService.login(request, response);
        return ResponseEntity.ok(ApiResponse.success("Connexion réussie.", auth));
    }

    @Operation(summary = "Renouveler l'access token à partir du refresh token (cookie)")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            HttpServletRequest request,
            HttpServletResponse response) {

        AuthResponse auth = authService.refresh(request, response);
        return ResponseEntity.ok(ApiResponse.success("Token renouvelé.", auth));
    }

    @Operation(summary = "Se déconnecter (invalide les cookies)")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            HttpServletRequest request,
            HttpServletResponse response) {

        authService.logout(request, response);
        return ResponseEntity.ok(ApiResponse.success("Déconnexion réussie.", null));
    }

    @Operation(summary = "Configurer le tenant pour un utilisateur OAuth2 nouvellement créé")
    @PostMapping("/setup-tenant")
    public ResponseEntity<ApiResponse<AuthResponse>> setupTenant(
            @RequestBody Map<String, Object> body,
            HttpServletResponse response) {

        Long   userId       = Long.valueOf(body.get("userId").toString());
        String nomEntreprise = body.get("nomEntreprise").toString();
        AuthResponse auth = authService.setupTenant(userId, nomEntreprise, response);
        return ResponseEntity.ok(ApiResponse.success("Entreprise configurée.", auth));
    }
}
