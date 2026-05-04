package com.btpfacture.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Arrays;
import java.util.Optional;

/**
 * Utilitaires de gestion des cookies HttpOnly pour les tokens JWT.
 */
public final class CookieUtils {

    public static final String ACCESS_TOKEN_COOKIE = "access_token";
    public static final String REFRESH_TOKEN_COOKIE = "refresh_token";

    private CookieUtils() {
    }

    /**
     * Extrait la valeur d'un cookie depuis la requête.
     */
    public static Optional<String> extractCookieValue(HttpServletRequest request, String name) {
        if (request.getCookies() == null) {
            return Optional.empty();
        }
        return Arrays.stream(request.getCookies())
                .filter(c -> name.equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst();
    }

    /**
     * Ajoute un cookie sécurisé dans la réponse HTTP.
     *
     * @param response réponse HTTP
     * @param name     nom du cookie
     * @param value    valeur du cookie
     * @param maxAge   durée de vie en secondes (-1 = session cookie)
     * @param secure   true en production (HTTPS uniquement)
     * @param sameSite "Strict" en prod, "Lax" en dev
     * @param domain   domaine (null = hôte courant)
     */
    public static void addCookie(HttpServletResponse response,
            String name,
            String value,
            int maxAge,
            boolean secure,
            String sameSite,
            String domain) {

        StringBuilder sb = new StringBuilder();
        sb.append(name).append("=").append(value).append("; ");
        sb.append("HttpOnly; ");
        sb.append("Path=/; ");
        sb.append("Max-Age=").append(maxAge).append("; ");

        if (secure) {
            sb.append("Secure; ");
        }
        if (sameSite != null && !sameSite.isBlank()) {
            sb.append("SameSite=").append(sameSite).append("; ");
        }
        if (domain != null && !domain.isBlank()) {
            sb.append("Domain=").append(domain).append("; ");
        }

        response.addHeader("Set-Cookie", sb.toString().trim());
    }

    /**
     * Efface un cookie en le remplaçant par un cookie expiré.
     */
    public static void clearCookie(HttpServletResponse response, String name) {
        Cookie expired = new Cookie(name, "");
        expired.setPath("/");
        expired.setMaxAge(0);
        expired.setHttpOnly(true);
        response.addCookie(expired);
    }
}
