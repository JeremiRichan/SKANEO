package com.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Base64;
import java.util.Objects;

import com.dao.impl.CopieExamenDAO;
import com.model.CopieExamen;
import com.service.CopieExamenService;
import com.service.CopieExamenService.Generation;
import com.service.CopieExamenService.Refus;
import com.service.QRCodeService;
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
    private static final String FORMULAIRE = "/WEB-INF/views/presence.jsp";
    private static final String RESULTAT = "/WEB-INF/views/copie-examen.jsp";
    private final CopieExamenService service = new CopieExamenService(
            new CopieExamenDAO(), new TokenGenerator(), new QRCodeService());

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
        requete.getRequestDispatcher(FORMULAIRE).forward(requete, reponse);
    }

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse) throws ServletException, IOException {
        requete.setCharacterEncoding(StandardCharsets.UTF_8.name());
        HttpSession session = requete.getSession(false);
        String csrf = session == null ? null : (String) session.getAttribute(JetonFormulaire.ATTRIBUT);
        if (csrf == null || !csrf.equals(requete.getParameter("csrf"))) {
            erreur(requete, reponse, HttpServletResponse.SC_FORBIDDEN, "Session expirée ou formulaire invalide.");
            return;
        }
        requete.setAttribute("csrf", csrf);

        CopieExamen copie;
        try {
            String action = Objects.toString(requete.getParameter("action"), "");
            copie = switch (action) {
                case "scanner" -> {
                    String code = requete.getParameter("code");
                    yield TokenGenerator.estValide(code) ? verifierFeuille(requete, code) : scannerBadge(requete, code);
                }
                case "scanner-badge" -> scannerBadge(requete, requete.getParameter("badge"));
                case "generer" -> afficherGeneration(requete, service.generer(examenId(requete), matricule(requete)));
                case "rechercher" -> service.rechercher(examenId(requete), matricule(requete));
                case "verifier" -> verifierFeuille(requete, requete.getParameter("token"));
                case "reimprimer" -> {
                    if (!"oui".equals(requete.getParameter("confirmation"))) {
                        throw new IllegalArgumentException("Confirmez le remplacement du QR Code.");
                    }
                    yield afficherQr(requete, service.reimprimer(copieId(requete), versionQr(requete)),
                            "Le nouveau QR Code est prêt. L’ancien est invalidé.");
                }
                case "confirmer-impression" -> {
                    CopieExamen imprimee = service.confirmerImpression(copieId(requete), versionQr(requete));
                    requete.setAttribute("message", "Impression confirmée.");
                    yield imprimee;
                }
                default -> throw new IllegalArgumentException("Action ExamQR inconnue.");
            };
        } catch (IllegalArgumentException e) {
            erreur(requete, reponse, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            return;
        } catch (Refus e) {
            if (e.motif() == CopieExamenService.Motif.PLUSIEURS_EPREUVES) {
                requete.setAttribute("epreuves", e.epreuves());
            }
            int statut = switch (e.motif()) {
                case NON_INSCRIT, AUCUNE_EPREUVE -> 422;
                case TOKEN_INVALIDE, BADGE_INVALIDE -> HttpServletResponse.SC_BAD_REQUEST;
                case COPIE_ABSENTE, TOKEN_INCONNU -> HttpServletResponse.SC_NOT_FOUND;
                default -> HttpServletResponse.SC_CONFLICT;
            };
            erreur(requete, reponse, statut, e.getMessage());
            return;
        } catch (SQLException | IOException e) {
            getServletContext().log("ExamQR : traitement de la copie impossible", e);
            erreur(requete, reponse, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible de préparer la copie. Vérifiez la connexion au serveur, puis relisez le badge.");
            return;
        }
        requete.setAttribute("copie", copie);
        requete.getRequestDispatcher(RESULTAT).forward(requete, reponse);
    }

    private CopieExamen scannerBadge(HttpServletRequest requete, String code) throws SQLException, IOException, Refus {
        requete.setAttribute("matriculeLu", code);
        return afficherGeneration(requete, service.scannerBadge(code));
    }

    private CopieExamen afficherGeneration(HttpServletRequest requete, Generation generation) {
        if (generation.png() == null) {
            requete.setAttribute("message", "Cette copie existe déjà. Son QR Code reste valable.");
            return generation.copie();
        }
        return afficherQr(requete, generation, "La feuille d’examen est prête à imprimer.");
    }

    private CopieExamen verifierFeuille(HttpServletRequest requete, String code) throws SQLException, Refus {
        CopieExamen copie = service.verifier(code);
        requete.setAttribute("verification", true);
        requete.setAttribute("message", "Le QR Code correspond à cette copie.");
        return copie;
    }

    private CopieExamen afficherQr(HttpServletRequest requete, Generation generation, String message) {
        String png = Base64.getEncoder().encodeToString(generation.png());
        requete.setAttribute("qrPng", "data:image/png;base64," + png);
        requete.setAttribute("message", message);
        return generation.copie();
    }

    private String matricule(HttpServletRequest requete) {
        String numero = Objects.toString(requete.getParameter("matricule"), "").strip();
        if (numero.isEmpty() || numero.length() > 20) {
            throw new IllegalArgumentException("Saisissez un numéro d’inscription de 1 à 20 caractères.");
        }
        return numero;
    }

    private int examenId(HttpServletRequest requete) {
        return (int) entierPositif(requete.getParameter("examen"), Integer.MAX_VALUE, "Sélectionnez un examen.");
    }

    private long copieId(HttpServletRequest requete) {
        return entierPositif(requete.getParameter("copie"), Long.MAX_VALUE, "Identifiant de copie invalide.");
    }

    private int versionQr(HttpServletRequest requete) {
        return (int) entierPositif(requete.getParameter("version"), Integer.MAX_VALUE, "Version de QR Code invalide.");
    }

    private long entierPositif(String valeur, long maximum, String message) {
        try {
            long nombre = Long.parseLong(valeur);
            if (nombre > 0 && nombre <= maximum) {
                return nombre;
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(message, e);
        }
        throw new IllegalArgumentException(message);
    }

    private void erreur(HttpServletRequest requete, HttpServletResponse reponse, int statut, String message)
            throws ServletException, IOException {
        reponse.setStatus(statut);
        requete.setAttribute("erreur", message);
        requete.getRequestDispatcher(RESULTAT).forward(requete, reponse);
    }
}
