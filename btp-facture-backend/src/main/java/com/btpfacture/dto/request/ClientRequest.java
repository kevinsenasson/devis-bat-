package com.btpfacture.dto.request;

import com.btpfacture.entity.enums.TypeClient;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClientRequest {

    @NotNull(message = "Le type de client est obligatoire")
    private TypeClient typeClient;

    // Particulier
    @Size(max = 100)
    private String prenom;

    @Size(max = 100)
    private String nom;

    // Professionnel
    @Size(max = 200)
    private String raisonSociale;

    @Size(max = 14, message = "Le SIRET doit contenir 14 chiffres")
    private String siret;

    // Commun
    @Size(max = 255)
    private String adresse;

    @Size(max = 100)
    private String ville;

    @Size(max = 10)
    private String codePostal;

    @Size(max = 20)
    private String telephone;

    @Email(message = "Format d'email invalide")
    @Size(max = 255)
    private String email;

    private String notes;
}
