package com.btpfacture.service;

import com.btpfacture.config.JwtConfig;
import com.btpfacture.dto.request.LoginRequest;
import com.btpfacture.dto.request.RegisterRequest;
import com.btpfacture.dto.response.AuthResponse;
import com.btpfacture.entity.*;
import com.btpfacture.entity.enums.AuthProvider;
import com.btpfacture.entity.enums.UserRole;
import com.btpfacture.exception.BusinessException;
import com.btpfacture.exception.InvalidTokenException;
import com.btpfacture.exception.ResourceNotFoundException;
import com.btpfacture.repository.RefreshTokenRepository;
import com.btpfacture.repository.TenantRepository;
import com.btpfacture.repository.UserRepository;
import com.btpfacture.security.CustomUserDetails;
import com.btpfacture.security.JwtTokenProvider;
import com.btpfacture.util.CookieUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Service d'authentification : inscription, connexion, refresh, déconnexion.
 * Tous les tokens sont émis dans des cookies HttpOnly.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtConfig jwtConfig;
    private final PasswordEncoder passwordEncoder;

    // ─── Inscription email/password ──────────────────────────────────────────

    @Transactional
    public AuthResponse register(RegisterRequest request, HttpServletResponse response) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Un compte existe déjà avec cet email.");
        }

        // Création du tenant (entreprise)
        Tenant tenant = new Tenant();
        tenant.setNom(request.getNomEntreprise());
        tenant.setSetupComplete(false);
        tenantRepository.save(tenant);

        // Création de l'utilisateur admin du tenant
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPrenom(request.getPrenom());
        user.setNom(request.getNom());
        user.setRole(UserRole.ROLE_ADMIN);
        user.setAuthProvider(AuthProvider.LOCAL);
        user.setActif(true);
        user.setTenant(tenant);
        userRepository.save(user);

        CustomUserDetails userDetails = CustomUserDetails.from(user);
        issueTokenCookies(userDetails, response);

        return buildAuthResponse(user, tenant);
    }

    // ─── Connexion email/password ─────────────────────────────────────────────

    @Transactional
    public AuthResponse login(LoginRequest request, HttpServletResponse response) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
        User user = userRepository.findById(userDetails.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userDetails.getUserId()));
        Tenant tenant = user.getTenant();

        issueTokenCookies(userDetails, response);
        return buildAuthResponse(user, tenant);
    }

    // ─── Rotation du refresh token ────────────────────────────────────────────

    @Transactional
    public AuthResponse refresh(HttpServletRequest request, HttpServletResponse response) {
        String refreshTokenValue = CookieUtils
                .extractCookieValue(request, CookieUtils.REFRESH_TOKEN_COOKIE)
                .orElseThrow(() -> new InvalidTokenException("Refresh token absent."));

        RefreshToken storedToken = refreshTokenRepository.findByToken(refreshTokenValue)
                .orElseThrow(() -> new InvalidTokenException("Refresh token invalide."));

        if (storedToken.isExpired() || storedToken.isUsed()) {
            throw new InvalidTokenException("Refresh token expiré ou déjà utilisé.");
        }

        // Invalider l'ancien token (rotation)
        storedToken.setUsed(true);
        refreshTokenRepository.save(storedToken);

        User user = storedToken.getUser();
        CustomUserDetails userDetails = CustomUserDetails.from(user);
        issueTokenCookies(userDetails, response);

        return buildAuthResponse(user, user.getTenant());
    }

    // ─── Déconnexion ─────────────────────────────────────────────────────────

    @Transactional
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        // Invalider le refresh token côté serveur
        CookieUtils.extractCookieValue(request, CookieUtils.REFRESH_TOKEN_COOKIE)
                .flatMap(refreshTokenRepository::findByToken)
                .ifPresent(token -> {
                    token.setUsed(true);
                    refreshTokenRepository.save(token);
                });

        CookieUtils.clearCookie(response, CookieUtils.ACCESS_TOKEN_COOKIE);
        CookieUtils.clearCookie(response, CookieUtils.REFRESH_TOKEN_COOKIE);
    }

    // ─── Configuration du tenant (OAuth2 nouveaux utilisateurs) ──────────────

    @Transactional
    public AuthResponse setupTenant(Long userId, String nomEntreprise, HttpServletResponse response) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (user.getTenant() != null) {
            throw new BusinessException("Cet utilisateur a déjà un tenant configuré.");
        }

        Tenant tenant = new Tenant();
        tenant.setNom(nomEntreprise);
        tenant.setSetupComplete(false);
        tenantRepository.save(tenant);

        user.setTenant(tenant);
        userRepository.save(user);

        CustomUserDetails userDetails = CustomUserDetails.from(user);
        issueTokenCookies(userDetails, response);

        return buildAuthResponse(user, tenant);
    }

    // ─── Émission des cookies JWT (appelé aussi par OAuth2SuccessHandler) ─────

    public void issueTokenCookies(CustomUserDetails userDetails, HttpServletResponse response) {
        String accessToken = jwtTokenProvider.generateAccessToken(userDetails);
        String refreshToken = UUID.randomUUID().toString();

        // Persister le refresh token
        User user = userRepository.getReferenceById(userDetails.getUserId());
        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setToken(refreshToken);
        rt.setExpiryDate(LocalDateTime.now().plusSeconds(jwtConfig.getRefreshTokenExpiration()));
        rt.setUsed(false);
        refreshTokenRepository.save(rt);

        // Nettoyage des tokens expirés/utilisés de cet utilisateur (best effort)
        refreshTokenRepository.deleteExpiredAndUsedTokens(LocalDateTime.now());

        boolean secureCookie = isProductionProfile();

        CookieUtils.addCookie(response,
                CookieUtils.ACCESS_TOKEN_COOKIE,
                accessToken,
                (int) jwtConfig.getAccessTokenExpiration(),
                secureCookie,
                secureCookie ? "Strict" : "Lax",
                null);

        CookieUtils.addCookie(response,
                CookieUtils.REFRESH_TOKEN_COOKIE,
                refreshToken,
                (int) jwtConfig.getRefreshTokenExpiration(),
                secureCookie,
                secureCookie ? "Strict" : "Lax",
                null);
    }

    // ─── Helpers privés ──────────────────────────────────────────────────────

    private AuthResponse buildAuthResponse(User user, Tenant tenant) {
        return AuthResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .prenom(user.getPrenom())
                .nom(user.getNom())
                .role(user.getRole())
                .tenantId(tenant != null ? tenant.getId() : null)
                .tenantNom(tenant != null ? tenant.getNom() : null)
                .setupComplete(tenant != null ? tenant.isSetupComplete() : false)
                .build();
    }

    /**
     * Détermine si on est en profil de production pour les flags
     * Secure/SameSite=Strict.
     * À adapter si vous utilisez un bean Environment injecté.
     */
    private boolean isProductionProfile() {
        String profile = System.getProperty("spring.profiles.active", "");
        return profile.contains("prod");
    }
}
