package com.btpfacture.exception;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur fictif utilisé uniquement pour tester GlobalExceptionHandler.
 * Ne fait pas partie du code de production.
 */
@RestController
@RequestMapping("/test")
public class TestExceptionController {

    @GetMapping("/not-found")
    public void notFound() {
        throw new ResourceNotFoundException("Resource", "id", 42L);
    }

    @GetMapping("/business")
    public void business() {
        throw new BusinessException("Règle métier violée.");
    }

    @GetMapping("/error")
    public void error() {
        throw new RuntimeException("Erreur inattendue.");
    }
}
