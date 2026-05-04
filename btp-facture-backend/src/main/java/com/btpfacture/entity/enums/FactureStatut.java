package com.btpfacture.entity.enums;

public enum FactureStatut {
    BROUILLON, // En cours de rédaction
    EMISE, // Envoyée au client, en attente de paiement
    PARTIELLEMENT_PAYEE, // Paiement partiel reçu
    PAYEE, // Intégralement réglée
    EN_RETARD, // Date d'échéance dépassée sans paiement complet
    ANNULEE // Annulée (avoir émis)
}
