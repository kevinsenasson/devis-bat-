package com.btpfacture.integration;

import com.btpfacture.dto.request.LoginRequest;
import com.btpfacture.dto.request.RegisterRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration du flux d'authentification.
 * Utilise H2 en mémoire (profil test).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired MockMvc       mockMvc;
    @Autowired ObjectMapper  objectMapper;

    @Test
    void register_login_logout_fullFlow() throws Exception {
        // 1. Inscription
        RegisterRequest register = new RegisterRequest();
        register.setEmail("integration@test.fr");
        register.setPassword("Password1!");
        register.setPrenom("Test");
        register.setNom("User");
        register.setNomEntreprise("Test Entreprise");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("integration@test.fr"))
                .andExpect(cookie().exists("access_token"))
                .andExpect(cookie().exists("refresh_token"));

        // 2. Connexion
        LoginRequest login = new LoginRequest();
        login.setEmail("integration@test.fr");
        login.setPassword("Password1!");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tenantNom").value("Test Entreprise"))
                .andExpect(cookie().exists("access_token"));
    }

    @Test
    void register_shouldReturn400_whenEmailAlreadyExists() throws Exception {
        RegisterRequest register = new RegisterRequest();
        register.setEmail("doublon@test.fr");
        register.setPassword("Password1!");
        register.setPrenom("A");
        register.setNom("B");
        register.setNomEntreprise("Doublon SA");

        // Première inscription
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isOk());

        // Deuxième inscription avec le même email
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void login_shouldReturn401_withWrongCredentials() throws Exception {
        LoginRequest login = new LoginRequest();
        login.setEmail("inexistant@test.fr");
        login.setPassword("WrongPassword1!");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isUnauthorized());
    }
}
