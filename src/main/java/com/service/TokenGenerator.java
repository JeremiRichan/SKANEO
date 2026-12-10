package com.service;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Génère les tokens aléatoires utilisés dans les QR codes des copies d’examen.
 * Chaque token contient 256 bits aléatoires, sans information sur l’étudiant.
 */
public class TokenGenerator {
    private static final int TAILLE_OCTETS = 32;
    // Un caractère Base64 représente 6 bits ; aucun caractère de remplissage n’est ajouté.
    private static final int TAILLE_ENCODEE = (TAILLE_OCTETS * Byte.SIZE + 5) / 6;
    private static final Base64.Encoder ENCODEUR = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODEUR = Base64.getUrlDecoder();

    private final SecureRandom aleatoire = new SecureRandom();

    /**
     * Produit un token de 43 caractères au format Base64 URL sans remplissage.
     * L’encodage facilite le transport du token ; il ne le chiffre pas.
     */
    public String generer() {
        byte[] octetsAleatoires = new byte[TAILLE_OCTETS];
        aleatoire.nextBytes(octetsAleatoires);
        return ENCODEUR.encodeToString(octetsAleatoires);
    }

    /**
     * Vérifie le format du token, sans vérifier son existence en base de données.
     */
    public static boolean estValide(String token) {
        if (token == null || token.length() != TAILLE_ENCODEE) {
            return false;
        }

        try {
            byte[] octets = DECODEUR.decode(token);
            if (octets.length != TAILLE_OCTETS) {
                return false;
            }

            // Refuse les écritures non canoniques que le décodeur Base64 accepte aussi.
            String tokenCanonique = ENCODEUR.encodeToString(octets);
            return token.equals(tokenCanonique);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
