package com.service;

import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;

/** Préparation d’une feuille à partir du badge, sans persistance ni accès JDBC. */
public class GenerationFeuilleService {
    private final TokenGenerator tokens = new TokenGenerator();
    private final QRCodeService qrs = new QRCodeService();

    public record Feuille(String token, String numInscription, String nom, String prenom,
            String nomComplet, String niveau, LocalDate date) implements Serializable {
        public String identite() {
            return nomComplet.isEmpty() ? (prenom + " " + nom).strip() : nomComplet;
        }
    }

    public Feuille preparer(String numero, String nom, String prenom, String nomComplet, String niveau) {
        numero = texte(numero, 20);
        if (!numero.matches("[A-Za-z0-9][A-Za-z0-9/_-]{0,19}")) {
            throw new IllegalArgumentException("Le badge doit contenir un numéro d’inscription valide (1 à 20 caractères).");
        }
        return new Feuille(tokens.generer(), numero, texte(nom, 200), texte(prenom, 200),
                texte(nomComplet, 400), texte(niveau, 40), LocalDate.now());
    }

    public byte[] genererQr(Feuille feuille) throws IOException {
        return qrs.genererPng(feuille.token());
    }

    private String texte(String valeur, int maximum) {
        String resultat = valeur == null ? "" : valeur.strip();
        if (resultat.length() > maximum) {
            throw new IllegalArgumentException("Une information du badge est trop longue.");
        }
        return resultat;
    }
}
