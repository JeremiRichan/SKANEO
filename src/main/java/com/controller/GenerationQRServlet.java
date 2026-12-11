package com.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import com.service.GenerationFeuilleService;
import com.service.GenerationFeuilleService.Feuille;
import com.service.TokenGenerator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet(urlPatterns = { "/examqr", "/examqr/" })
public class GenerationQRServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String FEUILLES = "examqr.feuilles";
    private static final String RESULTAT = "/WEB-INF/views/copie-examen.jsp";
    private final GenerationFeuilleService generateur = new GenerationFeuilleService();

    @Override
    protected void service(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        reponse.setHeader("Cache-Control", "no-store");
        reponse.setHeader("Referrer-Policy", "no-referrer");
        reponse.setHeader("Content-Security-Policy", "default-src 'none'; img-src data:; media-src 'self' blob:; style-src 'self'; "
                + "script-src 'self'; form-action 'self'; frame-ancestors 'none'; base-uri 'none'");
        super.service(requete, reponse);
    }

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse) throws ServletException, IOException {
        requete.setAttribute("csrf", JetonFormulaire.obtenir(requete.getSession()));
        requete.getRequestDispatcher("/WEB-INF/views/presence.jsp").forward(requete, reponse);
    }

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse) throws ServletException, IOException {
        requete.setCharacterEncoding(StandardCharsets.UTF_8.name());
        HttpSession session = requete.getSession(false);
        String csrf = session == null ? null : (String) session.getAttribute(JetonFormulaire.ATTRIBUT);
        if (csrf == null || !csrf.equals(requete.getParameter("csrf"))) {
            erreur(requete, reponse, 403, "Session expirée. Revenez au scanner puis relisez le badge.");
            return;
        }
        try {
            String action = Objects.toString(requete.getParameter("action"), "");
            String code = requete.getParameter("code");
            boolean verification = "verifier".equals(action) || ("scanner".equals(action) && TokenGenerator.estValide(code));
            Feuille feuille;
            synchronized (session) {
                Map<String, Feuille> feuilles = feuilles(session);
                if (verification) {
                    String token = "verifier".equals(action) ? requete.getParameter("token") : code;
                    feuille = feuilles.get(token);
                    if (feuille == null) {
                        erreur(requete, reponse, 404, "Cette copie n’est pas disponible dans cette session. Scannez le badge pour préparer une feuille.");
                        return;
                    }
                } else {
                    String numero = switch (action) {
                        case "scanner" -> code;
                        case "scanner-badge" -> requete.getParameter("badge");
                        default -> throw new IllegalArgumentException("Action de génération inconnue.");
                    };
                    feuille = generateur.preparer(numero, requete.getParameter("nom"), requete.getParameter("prenom"),
                            requete.getParameter("nomComplet"), requete.getParameter("niveau"));
                }
                // Ne mémoriser la feuille que lorsque son QR a été produit avec succès.
                requete.setAttribute("qrPng", "data:image/png;base64," + Base64.getEncoder().encodeToString(generateur.genererQr(feuille)));
                feuilles.put(feuille.token(), feuille);
                while (feuilles.size() > 100) feuilles.remove(feuilles.keySet().iterator().next());
            }
            requete.setAttribute("feuille", feuille);
            requete.setAttribute("message", verification ? "QR de copie reconnu dans cette session." : "La feuille d’examen est prête à imprimer.");
            requete.getRequestDispatcher(RESULTAT).forward(requete, reponse);
        } catch (IllegalArgumentException e) {
            erreur(requete, reponse, 400, e.getMessage());
        } catch (IOException e) {
            getServletContext().log("ExamQR : création du QR Code impossible", e);
            erreur(requete, reponse, 500, "Impossible de créer l’image du QR Code. Réessayez la préparation de la feuille.");
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Feuille> feuilles(HttpSession session) {
        Map<String, Feuille> feuilles = (Map<String, Feuille>) session.getAttribute(FEUILLES);
        if (feuilles == null) {
            feuilles = new LinkedHashMap<>();
            session.setAttribute(FEUILLES, feuilles);
        }
        return feuilles;
    }

    private void erreur(HttpServletRequest requete, HttpServletResponse reponse, int statut, String message)
            throws ServletException, IOException {
        reponse.setStatus(statut);
        requete.setAttribute("erreur", message);
        requete.getRequestDispatcher(RESULTAT).forward(requete, reponse);
    }
}
