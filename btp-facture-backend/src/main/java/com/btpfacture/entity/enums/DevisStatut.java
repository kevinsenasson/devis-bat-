package com.btpfacture.entity.enums;

public enum DevisStatut {
    BROUILLON, // En cours de rédaction
    ENVOYE, // Envoyé au client
    ACCEPTE, // Signé / accepté par le client
    REFUSE, // Refusé par le client
    EXPIRE // Date de validité dépassée
}
