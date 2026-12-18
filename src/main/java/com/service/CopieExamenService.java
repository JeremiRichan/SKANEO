package com.service;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.dao.impl.CopieExamenDAO;
import com.data.ConnexionDB;
import com.model.CopieExamen;
import com.model.CopieExamen.Statut;
import com.model.Examen;

public class CopieExamenService {
    private static final int DOUBLON_MYSQL = 1062;

    private final CopieExamenDAO dao;
    private final TokenGenerator tokens;
    private final QRCodeService qrs;

    public CopieExamenService(CopieExamenDAO dao, TokenGenerator tokens, QRCodeService qrs) {
        this.dao = dao;
        this.tokens = tokens;
        this.qrs = qrs;
    }

    public CopieExamen rechercher(int examenId, String numInscription) throws SQLException, Refus {
        try (Connection connexion = ConnexionDB.getConnection()) {
            return dao.trouverParInscription(connexion, examenId, numInscription)
                    .orElseThrow(() -> new Refus(Motif.COPIE_ABSENTE));
        }
    }

    public CopieExamen verifier(String token) throws SQLException, Refus {
        if (!TokenGenerator.estValide(token)) {
            throw new Refus(Motif.TOKEN_INVALIDE);
        }
        try (Connection connexion = ConnexionDB.getConnection()) {
            return dao.trouverParHash(connexion, HashService.sha256(token))
                    .orElseThrow(() -> new Refus(Motif.TOKEN_INCONNU));
        }
    }

    public Generation generer(int examenId, String numero) throws SQLException, IOException, Refus {
        return preparerCopie(numero, examenId);
    }

    public Generation scannerBadge(String numero) throws SQLException, IOException, Refus {
        return preparerCopie(numero, null);
    }

    /**
     * Point d'entrée principal :
     * 1) on nettoie/valide le matricule,
     * 2) on cherche les épreuves ouvertes pour cet étudiant aujourd'hui,
     * 3) on choisit l'épreuve (ou on demande à l'opérateur de choisir),
     * 4) on crée la copie si besoin, sinon on retrouve la copie existante.
     */
    private Generation preparerCopie(String badge, Integer choix) throws SQLException, IOException, Refus {
        String numero = badge == null ? "" : badge.strip();
        if (!numero.matches("[A-Za-z0-9][A-Za-z0-9/_-]{0,19}")) {
            throw new Refus(Motif.BADGE_INVALIDE);
        }
        return enTransaction(connexion -> {
            List<Examen> examens = dao.examensPourBadge(connexion, numero);
            int examenId = choisirEpreuve(examens, choix);
            return genererOuRetrouver(connexion, examenId, numero);
        });
    }

    private int choisirEpreuve(List<Examen> examens, Integer choix) throws Refus {
        if (choix != null) {
            if (examens.stream().noneMatch(examen -> examen.id() == choix)) {
                throw new Refus(Motif.NON_INSCRIT);
            }
            return choix;
        }
        if (examens.isEmpty()) {
            throw new Refus(Motif.AUCUNE_EPREUVE);
        }
        if (examens.size() > 1) {
            throw new Refus(Motif.PLUSIEURS_EPREUVES, examens, null);
        }
        return examens.get(0).id();
    }

    public Generation reimprimer(long copieId, int versionQr) throws SQLException, IOException, Refus {
        return enTransaction(connexion -> {
            CopieExamen copie = verrouillerVersion(connexion, copieId, versionQr);
            if (!copie.reimprimable()) {
                throw new Refus(Motif.REIMPRESSION_INTERDITE);
            }
            NouveauQR qr = creerQR();
            if (!dao.remplacerHash(connexion, copieId, qr.hash())) {
                throw new Refus(Motif.CONFLIT_TOKEN);
            }
            return new Generation(dao.trouverParId(connexion, copieId).orElseThrow(), qr.png());
        });
    }

    public CopieExamen confirmerImpression(long copieId, int versionQr) throws SQLException, IOException, Refus {
        return enTransaction(connexion -> {
            CopieExamen copie = verrouillerVersion(connexion, copieId, versionQr);
            if (copie.impressionEnAttente()) {
                dao.marquerImprimee(connexion, copieId);
                return dao.trouverParId(connexion, copieId).orElseThrow();
            }
            if (copie.statut() == Statut.IMPRIMEE) {
                return copie;
            }
            throw new Refus(Motif.IMPRESSION_INTERDITE);
        });
    }

    private CopieExamen verrouillerVersion(Connection connexion, long copieId, int versionQr)
            throws SQLException, Refus {
        CopieExamen copie = dao.verrouillerCopie(connexion, copieId)
                .orElseThrow(() -> new Refus(Motif.COPIE_ABSENTE));
        if (copie.versionQr() != versionQr) {
            throw new Refus(Motif.VERSION_MODIFIEE);
        }
        return copie;
    }

    private NouveauQR creerQR() throws IOException {
        String token = tokens.generer();
        return new NouveauQR(HashService.sha256(token), qrs.genererPng(token));
    }

    private Generation genererOuRetrouver(Connection connexion, int examenId, String numInscription)
            throws SQLException, IOException {
        var existante = dao.trouverParInscription(connexion, examenId, numInscription);
        if (existante.isPresent()) {
            return new Generation(existante.get(), null);
        }
        NouveauQR qr = creerQR();
        try {
            dao.inserer(connexion, examenId, numInscription, qr.hash());
        } catch (SQLException e) {
            // Un INSERT concurrent peut avoir créé la copie depuis la première lecture.
            if (e.getErrorCode() == DOUBLON_MYSQL) {
                existante = dao.trouverParInscription(connexion, examenId, numInscription);
                if (existante.isPresent()) {
                    return new Generation(existante.get(), null);
                }
            }
            throw e;
        }
        CopieExamen copie = dao.trouverParInscription(connexion, examenId, numInscription).orElseThrow();
        return new Generation(copie, qr.png());
    }

    private <T> T enTransaction(Operation<T> operation) throws SQLException, IOException, Refus {
        try (Connection connexion = ConnexionDB.getConnection()) {
            connexion.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            connexion.setAutoCommit(false);
            try {
                T resultat = operation.executer(connexion);
                connexion.commit();
                return resultat;
            } catch (SQLException | IOException | Refus | RuntimeException e) {
                try {
                    connexion.rollback();
                } catch (SQLException erreurAnnulation) {
                    e.addSuppressed(erreurAnnulation);
                }
                if (e instanceof SQLException sql && sql.getErrorCode() == DOUBLON_MYSQL) {
                    throw new Refus(Motif.CONFLIT_TOKEN, List.of(), sql);
                }
                throw e;
            }
        }
    }

    public record Generation(CopieExamen copie, byte[] png) {
    }

    private record NouveauQR(byte[] hash, byte[] png) {
    }

    @FunctionalInterface
    private interface Operation<T> {
        T executer(Connection connexion) throws SQLException, IOException, Refus;
    }

    public enum Motif {
        BADGE_INVALIDE("Ce badge doit contenir le numéro d’inscription de l’étudiant (1 à 20 caractères)."),
        AUCUNE_EPREUVE("Aucune épreuve en cours pour ce badge. Vérifiez l’inscription et le planning du jour."),
        PLUSIEURS_EPREUVES("Plusieurs épreuves sont ouvertes pour ce badge. Sélectionnez celle de la copie."),
        NON_INSCRIT("Cet étudiant n’est pas inscrit à l’épreuve choisie ou son créneau est fermé."),
        COPIE_ABSENTE("Aucune copie ne correspond à cette recherche."),
        TOKEN_INVALIDE("Le résultat du scan doit être un token ExamQR valide de 43 caractères."),
        TOKEN_INCONNU("Ce QR Code est inconnu ou a été remplacé."),
        VERSION_MODIFIEE("Le QR Code a été remplacé. Recherchez à nouveau la copie."),
        REIMPRESSION_INTERDITE("La réimpression est réservée aux copies en attente ou déjà imprimées."),
        IMPRESSION_INTERDITE("Cette copie ne peut plus être marquée comme imprimée."),
        CONFLIT_TOKEN("Un conflit d’unicité empêche la génération. Recherchez la copie avant de réessayer.");

        private final String message;

        Motif(String message) {
            this.message = message;
        }
    }

    public static final class Refus extends Exception {
        private static final long serialVersionUID = 1L;
        private final Motif motif;
        private final List<Examen> epreuves;

        private Refus(Motif motif) {
            this(motif, List.of(), null);
        }

        private Refus(Motif motif, List<Examen> epreuves, Throwable cause) {
            super(motif.message, cause);
            this.motif = motif;
            this.epreuves = List.copyOf(epreuves);
        }

        public List<Examen> epreuves() {
            return epreuves;
        }

        public Motif motif() {
            return motif;
        }
    }
}
