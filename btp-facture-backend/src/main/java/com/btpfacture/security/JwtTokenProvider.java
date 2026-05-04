package com.btpfacture.security;

import com.btpfacture.config.JwtConfig;
import io.jsonwebtoken.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * Fournisseur JWT utilisant une paire de clés RSA (RS256).
 * <p>
 * - La clé PRIVÉE signe les tokens (côté serveur uniquement).
 * - La clé PUBLIQUE vérifie les tokens (peut être distribuée aux clients).
 * <p>
 * Claims du token d'accès :
 * - sub : email de l'utilisateur
 * - userId : ID en base
 * - tenantId : ID du tenant (entreprise)
 * - tenantNom : Nom du tenant pour l'affichage
 * - roles : Liste des rôles
 * - iss : Issuer (btp-facture)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    private final JwtConfig jwtConfig;

    /**
     * Génère un access token JWT signé avec la clé RSA privée.
     */
    public String generateAccessToken(CustomUserDetails userDetails) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtConfig.getAccessTokenExpiration() * 1000);

        List<String> roles = userDetails.getAuthorities().stream()
                .map(auth -> auth.getAuthority())
                .toList();

        return Jwts.builder()
                .subject(userDetails.getEmail())
                .issuer(jwtConfig.getIssuer())
                .issuedAt(now)
                .expiration(expiry)
                // Claims métier pour l'isolation multi-tenant
                .claim("userId", userDetails.getUserId())
                .claim("tenantId", userDetails.getTenantId())
                .claim("tenantNom", userDetails.getTenantNom())
                .claim("roles", roles)
                .signWith(jwtConfig.getPrivateKey(), Jwts.SIG.RS256)
                .compact();
    }

    /**
     * Vérifie un token JWT et retourne les claims si valide.
     *
     * @throws JwtException si le token est invalide, expiré ou malformé
     */
    public Claims validateAndExtractClaims(String token) {
        return Jwts.parser()
                .verifyWith(jwtConfig.getPublicKey())
                .requireIssuer(jwtConfig.getIssuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Extrait l'email (subject) du token sans vérifier l'expiration.
     * Utilisé uniquement pour les logs, jamais pour autoriser une requête.
     */
    public String extractEmailUnsafe(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(jwtConfig.getPublicKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
        } catch (Exception e) {
            return "inconnu";
        }
    }

    /**
     * Vérifie si le token est expiré (sans lever d'exception).
     */
    public boolean isTokenExpired(String token) {
        try {
            validateAndExtractClaims(token);
            return false;
        } catch (ExpiredJwtException e) {
            return true;
        } catch (JwtException e) {
            return true;
        }
    }

    /**
     * Extrait le userId depuis les claims du token.
     */
    public Long extractUserId(Claims claims) {
        return ((Number) claims.get("userId")).longValue();
    }

    /**
     * Extrait le tenantId depuis les claims du token.
     */
    public Long extractTenantId(Claims claims) {
        return ((Number) claims.get("tenantId")).longValue();
    }
}
