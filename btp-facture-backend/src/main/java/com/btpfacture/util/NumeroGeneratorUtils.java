package com.btpfacture.util;

/**
 * Utilitaire de formatage des numéros de documents.
 * Exemples : DEV-2026-0001, FAC-2026-0001
 *
 * La génération concurrente est gérée par {@code NumeroService}
 * via un verrou pessimiste sur {@code DocumentCounter}.
 */
public final class NumeroGeneratorUtils {

    public static final String PREFIX_DEVIS   = "DEV";
    public static final String PREFIX_FACTURE = "FAC";

    private NumeroGeneratorUtils() {}

    /**
     * Formate un numéro de document.
     *
     * @param prefix   préfixe (DEV, FAC, etc.)
     * @param annee    année sur 4 chiffres (ex: 2026)
     * @param compteur numéro séquentiel de l'année
     * @return chaîne formatée ex: DEV-2026-0001
     */
    public static String format(String prefix, int annee, long compteur) {
        return String.format("%s-%d-%04d", prefix, annee, compteur);
    }
}
