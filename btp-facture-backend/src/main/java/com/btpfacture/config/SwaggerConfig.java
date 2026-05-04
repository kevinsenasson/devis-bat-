package com.btpfacture.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration Swagger / SpringDoc OpenAPI.
 * UI disponible sur /swagger-ui.html
 * JSON disponible sur /api-docs
 */
@Configuration
@SecurityScheme(name = "cookieAuth", type = SecuritySchemeType.APIKEY, in = SecuritySchemeIn.COOKIE, paramName = "access_token", description = "Token JWT stocké dans le cookie HttpOnly 'access_token'")
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BTP Facture API")
                        .description("API REST pour la gestion des devis et factures dans le secteur du BTP. " +
                                "L'authentification utilise des cookies HttpOnly (access_token + refresh_token).")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("BTP Facture")
                                .email("support@btpfacture.fr"))
                        .license(new License()
                                .name("Propriétaire")
                                .url("https://btpfacture.fr")));
    }
}
