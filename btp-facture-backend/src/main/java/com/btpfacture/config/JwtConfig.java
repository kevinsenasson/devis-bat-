package com.btpfacture.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Chargement des clés RSA depuis les paths définis dans application.yml.
 * La clé privée doit être au format PKCS#8 (.der ou PEM sans headers).
 * La clé publique doit être au format X.509 (.der ou PEM sans headers).
 */
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "app.jwt")
public class JwtConfig {

    /** Chemin vers la clé privée RSA (PKCS#8). */
    private String privateKeyPath;

    /** Chemin vers la clé publique RSA (X.509). */
    private String publicKeyPath;

    /** Durée de vie de l'access token en secondes (ex: 900 = 15 min). */
    private long accessTokenExpiration;

    /** Durée de vie du refresh token en secondes (ex: 604800 = 7 jours). */
    private long refreshTokenExpiration;

    /** Issuer attendu dans les tokens JWT. */
    private String issuer;

    // ─── Chargement paresseux des clés ────────────────────────────────────────

    private PrivateKey cachedPrivateKey;
    private PublicKey  cachedPublicKey;

    /**
     * Retourne la clé privée RSA chargée depuis le fichier PEM configuré.
     */
    public synchronized PrivateKey getPrivateKey() {
        if (cachedPrivateKey == null) {
            cachedPrivateKey = loadPrivateKey(privateKeyPath);
        }
        return cachedPrivateKey;
    }

    /**
     * Retourne la clé publique RSA chargée depuis le fichier PEM configuré.
     */
    public synchronized PublicKey getPublicKey() {
        if (cachedPublicKey == null) {
            cachedPublicKey = loadPublicKey(publicKeyPath);
        }
        return cachedPublicKey;
    }

    // ─── Helpers privés ───────────────────────────────────────────────────────

    private PrivateKey loadPrivateKey(String path) {
        try {
            String pem = Files.readString(Paths.get(path));
            byte[] keyBytes = decodePem(pem,
                    "-----BEGIN PRIVATE KEY-----",
                    "-----END PRIVATE KEY-----");
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
            return KeyFactory.getInstance("RSA").generatePrivate(spec);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire la clé privée RSA : " + path, e);
        } catch (Exception e) {
            throw new IllegalStateException("Clé privée RSA invalide : " + path, e);
        }
    }

    private PublicKey loadPublicKey(String path) {
        try {
            String pem = Files.readString(Paths.get(path));
            byte[] keyBytes = decodePem(pem,
                    "-----BEGIN PUBLIC KEY-----",
                    "-----END PUBLIC KEY-----");
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            return KeyFactory.getInstance("RSA").generatePublic(spec);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire la clé publique RSA : " + path, e);
        } catch (Exception e) {
            throw new IllegalStateException("Clé publique RSA invalide : " + path, e);
        }
    }

    /**
     * Supprime les headers PEM et décode en Base64.
     */
    private byte[] decodePem(String pem, String header, String footer) {
        String stripped = pem
                .replace(header, "")
                .replace(footer, "")
                .replaceAll("\\s+", "");
        return Base64.getDecoder().decode(stripped);
    }
}
