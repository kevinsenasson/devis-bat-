package com.btpfacture.security;

import com.btpfacture.util.CookieUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtre JWT exécuté une seule fois par requête.
 * Lit le token depuis le cookie HttpOnly "access_token".
 * Si valide, alimente le SecurityContext pour que Spring Security autorise la
 * requête.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        // Lit le token depuis le cookie HttpOnly (jamais de header Authorization ici)
        String token = CookieUtils.extractCookieValue(request, CookieUtils.ACCESS_TOKEN_COOKIE).orElse(null);

        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            Claims claims = jwtTokenProvider.validateAndExtractClaims(token);
            Long userId = jwtTokenProvider.extractUserId(claims);

            // Ne charge l'utilisateur que si le SecurityContext est vide
            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                var userDetails = (CustomUserDetails) userDetailsService.loadUserById(userId);

                if (userDetails.isEnabled()) {
                    var authentication = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }

        } catch (ExpiredJwtException e) {
            // Token expiré → 401, le client doit rafraîchir via /api/auth/refresh
            log.debug("Access token expiré pour la requête : {}", request.getRequestURI());
        } catch (JwtException e) {
            // Token invalide (signature incorrecte, malformé, etc.)
            log.warn("Token JWT invalide : {} - URI: {}", e.getMessage(), request.getRequestURI());
        }

        filterChain.doFilter(request, response);
    }
}
