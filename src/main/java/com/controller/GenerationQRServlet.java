package com.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Objects;

import com.dao.impl.CopieExamenDAO;
import com.model.CopieExamen;
import com.model.Examen;
import com.service.CopieExamenService;
import com.service.CopieExamenService.Generation;
import com.service.CopieExamenService.Motif;
import com.service.CopieExamenService.Refus;
import com.service.QRCodeService;
import com.service.TokenGenerator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Contrôleur principal du module ExamQR.
 * Il reçoit les actions du scanner/page web, appelle le service métier,
 * puis affiche la page de résultat.
 */
@WebServlet(urlPatterns = { "/examqr", "/examqr/" })
public class GenerationQRServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String VUE_RESULTAT = "/WEB-INF/views/copie-examen.jsp";

    // Le service contient la logique métier (base de données + règles d'examen).
    private final CopieExamenService service = new CopieExamenService(
            new CopieExamenDAO(), new TokenGenerator(), new QRCodeService());

    @Override
    protected void service(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        // Sécurité de base pour une page qui manipule des données d'examen.
        reponse.setHeader("Cache-Control", "no-store");
        reponse.setHeader("Referrer-Policy", "no-referrer");
        reponse.setHeader("Content-Security-Policy",
                "default-src 'none'; img-src data:; media-src 'self' blob:; style-src 'self'; "
                        + "script-src 'self'; form-action 'self'; frame-ancestors 'none'; base-uri 'none'");
        super.service(requete, reponse);
    }

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        // Affiche la page de scan avec un jeton CSRF de session.
        requete.setAttribute("csrf", JetonFormulaire.obtenir(requete.getSession()));
        requete.getRequestDispatcher("/WEB-INF/views/presence.jsp").forward(requete, reponse);
    }

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        requete.setCharacterEncoding(StandardCharsets.UTF_8.name());

        // 1) Vérifier le jeton CSRF : la requête doit venir de notre formulaire.
        if (!csrfValide(requete)) {
            afficherErreur(requete, reponse, 403,
                    "Session expirée. Revenez au scanner puis recommencez.");
            return;
        }

        // Le jeton est remis dans la page pour les formulaires suivants (confirmer/réimprimer/choisir).
        HttpSession session = requete.getSession(false);
        if (session != null) {
            requete.setAttribute("csrf", JetonFormulaire.obtenir(session));
        }

        // 2) Lire l'action demandée par la page.
        String action = texte(requete.getParameter("action"));

        try {
            traiterAction(action, requete);
            requete.getRequestDispatcher(VUE_RESULTAT).forward(requete, reponse);
        } catch (Refus refus) {
            // Erreur métier prévue (badge inconnu, pas d'épreuve, conflit, etc.).
            gererRefus(refus, requete, reponse);
        } catch (IllegalArgumentException e) {
            afficherErreur(requete, reponse, 400, e.getMessage());
        } catch (Exception e) {
            // Erreur technique (base indisponible, QR impossible, etc.).
            getServletContext().log("ExamQR : erreur lors du traitement de l'action " + action, e);
            afficherErreur(requete, reponse, 500,
                    "Une erreur est survenue. Vérifiez la base de données puis réessayez.");
        }
    }

    private void traiterAction(String action, HttpServletRequest requete) throws Exception {
        switch (action) {
            case "scanner" -> traiterScan(requete);
            case "scanner-badge" -> preparerCopie(requete, texte(requete.getParameter("badge")), null);
            case "generer" -> preparerCopie(requete, texte(requete.getParameter("badge")),
                    entierObligatoire(requete.getParameter("examenId")));
            case "verifier" -> verifierCopie(requete);
            case "confirmer-impression" -> confirmerImpression(requete);
            case "reimprimer" -> reimprimer(requete);
            case "rechercher" -> rechercherCopie(requete);
            default -> throw new IllegalArgumentException("Action demandée inconnue.");
        }
    }

    /**
     * Action "scanner" : le code lu peut être un token de copie (QR feuille)
     * ou un matricule (QR badge).
     */
    private void traiterScan(HttpServletRequest requete) throws Exception {
        String code = texte(requete.getParameter("code"));
        if (TokenGenerator.estValide(code)) {
            // C'est un QR de copie : on vérifie le token en base.
            afficherCopie(requete, service.verifier(code), null,
                    "QR de copie reconnu. Voici les informations de la copie.");
        } else {
            // Sinon on considère que c'est un matricule de badge.
            preparerCopie(requete, code, null);
        }
    }

    /**
     * Prépare une copie pour un étudiant. Si plusieurs épreuves sont ouvertes,
     * le service lève un Refus contenant la liste des choix.
     */
    private void preparerCopie(HttpServletRequest requete, String matricule, Integer examenId)
            throws Exception {
        Generation generation = (examenId == null)
                ? service.scannerBadge(matricule)
                : service.generer(examenId, matricule);

        // Le QR n'est présent que lors de la première génération (nouveau token).
        String message = (generation.png() != null)
                ? "La feuille d’examen est prête. Imprimez-la puis confirmez l’impression."
                : "Une copie existe déjà pour cet étudiant et cette épreuve.";
        afficherCopie(requete, generation.copie(), generation.png(), message);
    }

    private void verifierCopie(HttpServletRequest requete) throws Exception {
        String token = texte(requete.getParameter("token"));
        afficherCopie(requete, service.verifier(token), null,
                "QR de copie reconnu. Vérifiez l’identité et le statut ci-dessous.");
    }

    private void confirmerImpression(HttpServletRequest requete) throws Exception {
        long copieId = longObligatoire(requete.getParameter("copieId"));
        int versionQr = entierObligatoire(requete.getParameter("versionQr"));
        CopieExamen copie = service.confirmerImpression(copieId, versionQr);
        afficherCopie(requete, copie, null, "L’impression de la copie est confirmée.");
    }

    private void reimprimer(HttpServletRequest requete) throws Exception {
        long copieId = longObligatoire(requete.getParameter("copieId"));
        int versionQr = entierObligatoire(requete.getParameter("versionQr"));
        Generation generation = service.reimprimer(copieId, versionQr);
        afficherCopie(requete, generation.copie(), generation.png(),
                "Nouveau QR généré. L’ancien QR ne fonctionne plus.");
    }

    private void rechercherCopie(HttpServletRequest requete) throws Exception {
        int examenId = entierObligatoire(requete.getParameter("examenId"));
        String matricule = texte(requete.getParameter("badge"));
        CopieExamen copie = service.rechercher(examenId, matricule);
        afficherCopie(requete, copie, null, "Copie retrouvée.");
    }

    private void afficherCopie(HttpServletRequest requete, CopieExamen copie, byte[] png, String message) {
        requete.setAttribute("copie", copie);
        requete.setAttribute("message", message);
        if (png != null) {
            requete.setAttribute("qrPng", "data:image/png;base64," + Base64.getEncoder().encodeToString(png));
        }
    }

    /**
     * Cas particulier : plusieurs épreuves possibles. On renvoie la liste pour
     * que l'opérateur choisisse la bonne épreuve.
     */
    private void gererRefus(Refus refus, HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        if (refus.motif() == Motif.PLUSIEURS_EPREUVES) {
            List<Examen> epreuves = refus.epreuves();
            requete.setAttribute("epreuves", epreuves);
            requete.setAttribute("badgeChoisi", texte(requete.getParameter("badge")));
            // Conserver aussi le code si l'action venait du scan caméra.
            if (requete.getAttribute("badgeChoisi").equals("")) {
                requete.setAttribute("badgeChoisi", texte(requete.getParameter("code")));
            }
            requete.setAttribute("erreur", refus.getMessage());
            requete.getRequestDispatcher(VUE_RESULTAT).forward(requete, reponse);
            return;
        }
        afficherErreur(requete, reponse, 400, refus.getMessage());
    }

    private boolean csrfValide(HttpServletRequest requete) {
        HttpSession session = requete.getSession(false);
        if (session == null) {
            return false;
        }
        Object attendu = session.getAttribute(JetonFormulaire.ATTRIBUT);
        String recu = requete.getParameter("csrf");
        return attendu instanceof String && attendu.equals(recu);
    }

    private void afficherErreur(HttpServletRequest requete, HttpServletResponse reponse,
            int statut, String message) throws ServletException, IOException {
        reponse.setStatus(statut);
        requete.setAttribute("erreur", message);
        requete.getRequestDispatcher(VUE_RESULTAT).forward(requete, reponse);
    }

    // --- Petites méthodes utilitaires de lecture des paramètres ---

    private String texte(String valeur) {
        return Objects.toString(valeur, "").strip();
    }

    private int entierObligatoire(String valeur) {
        try {
            return Integer.parseInt(texte(valeur));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Un identifiant numérique est attendu.");
        }
    }

    private long longObligatoire(String valeur) {
        try {
            return Long.parseLong(texte(valeur));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Un identifiant numérique est attendu.");
        }
    }
}
