package com.btpfacture.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Levée quand l'accès à une ressource est refusé pour ce tenant (403).
 * Ex: tentative d'accès à un devis appartenant à un autre tenant.
 */
@ResponseStatus(HttpStatus.FORBIDDEN)
public class TenantAccessDeniedException extends RuntimeException {

    public TenantAccessDeniedException(String message) {
        super(message);
    }

    public TenantAccessDeniedException() {
        super("Accès refusé : ressource inaccessible pour votre organisation.");
    }
}
