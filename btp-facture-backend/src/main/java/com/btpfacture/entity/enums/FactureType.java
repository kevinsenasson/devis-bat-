package com.btpfacture.entity.enums;

public enum FactureType {
    CLASSIQUE, // Facture standard
    ACOMPTE, // Facture d'acompte (% du total)
    SITUATION, // Facture de situation / avancement
    SOLDE, // Facture de solde (total - acomptes versés)
    AVOIR // Avoir / facture rectificative (montant négatif)
}
