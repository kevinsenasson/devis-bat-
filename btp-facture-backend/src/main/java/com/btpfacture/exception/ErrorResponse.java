package com.btpfacture.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Corps JSON standardisé pour toutes les erreurs API.
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private final int status;
    private final String message;
    private final String path;

    // Erreurs de validation champ par champ (ex: "email: format invalide")
    private final Map<String, String> fieldErrors;

    @Builder.Default
    private final LocalDateTime timestamp = LocalDateTime.now();
}
