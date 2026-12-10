package com.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

/**
 * Calcule les empreintes conservées dans la colonne token_hash de la base.
 * La lecture d’un QR permet de recalculer cette empreinte pour retrouver sa copie.
 */
public final class HashService {
    private static final String ALGORITHME = "SHA-256";

    private HashService() {
    }

    /**
     * Hache le texte exact du token en UTF-8 et renvoie une empreinte de 32 octets.
     * Le token n’est ni décodé depuis Base64 ni modifié avant le calcul.
     *
     * @throws NullPointerException si le token est null
     */
    public static byte[] sha256(String token) {
        Objects.requireNonNull(token, "Le token à hacher ne doit pas être null.");

        byte[] octetsToken = token.getBytes(StandardCharsets.UTF_8);
        MessageDigest hachage = creerHachage();
        return hachage.digest(octetsToken);
    }

    private static MessageDigest creerHachage() {
        try {
            // Une instance par calcul évite de partager un état entre les requêtes.
            return MessageDigest.getInstance(ALGORITHME);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 est requis par Java", e);
        }
    }
}
