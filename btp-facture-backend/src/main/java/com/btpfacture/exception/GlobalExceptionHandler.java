package com.btpfacture.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Gestionnaire global des exceptions.
 * Centralise la gestion de toutes les erreurs applicatives.
 * Les contrôleurs ne contiennent aucune logique de gestion d'erreur.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ─── Erreurs de validation Bean Validation (@Valid) ────────────────────────
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            if (error instanceof FieldError fieldError) {
                fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
            }
        });

        log.debug("Erreurs de validation sur {} : {}", request.getRequestURI(), fieldErrors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.builder()
                        .status(400)
                        .message("Données invalides. Vérifiez les champs en erreur.")
                        .fieldErrors(fieldErrors)
                        .path(request.getRequestURI())
                        .build());
    }

    // ─── Ressource introuvable (404) ──────────────────────────────────────────
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {

        log.debug("Ressource introuvable : {}", ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.builder()
                        .status(404)
                        .message(ex.getMessage())
                        .path(request.getRequestURI())
                        .build());
    }

    // ─── Règle métier violée (400) ────────────────────────────────────────────
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(
            BusinessException ex, HttpServletRequest request) {

        log.debug("Règle métier violée : {}", ex.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.builder()
                        .status(400)
                        .message(ex.getMessage())
                        .path(request.getRequestURI())
                        .build());
    }

    // ─── Token invalide ou expiré (401) ───────────────────────────────────────
    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ErrorResponse> handleInvalidToken(
            InvalidTokenException ex, HttpServletRequest request) {

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.builder()
                        .status(401)
                        .message(ex.getMessage())
                        .path(request.getRequestURI())
                        .build());
    }

    // ─── Mauvaises credentials (401) ──────────────────────────────────────────
    @ExceptionHandler({ BadCredentialsException.class, DisabledException.class })
    public ResponseEntity<ErrorResponse> handleBadCredentials(
            RuntimeException ex, HttpServletRequest request) {

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.builder()
                        .status(401)
                        .message("Email ou mot de passe incorrect.")
                        .path(request.getRequestURI())
                        .build());
    }

    // ─── Accès refusé au tenant (403) ─────────────────────────────────────────
    @ExceptionHandler({ TenantAccessDeniedException.class, AccessDeniedException.class })
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            RuntimeException ex, HttpServletRequest request) {

        log.warn("Accès refusé pour {} : {}", request.getRequestURI(), ex.getMessage());

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ErrorResponse.builder()
                        .status(403)
                        .message("Accès refusé. Vous n'avez pas les permissions nécessaires.")
                        .path(request.getRequestURI())
                        .build());
    }

    // ─── Erreur inattendue (500) ───────────────────────────────────────────────
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(
            Exception ex, HttpServletRequest request) {

        // Log complet en interne, message générique vers le client
        log.error("Erreur interne sur {} : {}", request.getRequestURI(), ex.getMessage(), ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.builder()
                        .status(500)
                        .message("Une erreur interne est survenue. Veuillez réessayer.")
                        .path(request.getRequestURI())
                        .build());
    }
}
