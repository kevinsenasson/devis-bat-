package com.btpfacture.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Inscription d'un nouvel utilisateur avec création de son tenant (entreprise).
 */
@Getter
@Setter
public class RegisterRequest {

    // ─── Informations utilisateur ─────────────────────────────────────────────
    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 100)
    private String prenom;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100)
    private String nom;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, max = 100, message = "Le mot de passe doit contenir entre 8 et 100 caractères")
    private String password;

    // ─── Informations entreprise (tenant) ─────────────────────────────────────
    @NotBlank(message = "Le nom de l'entreprise est obligatoire")
    @Size(max = 200)
    private String nomEntreprise;

    @Size(max = 14)
    private String siret;

    @Size(max = 10)
    private String codePostal;

    @Size(max = 100)
    private String ville;
}
