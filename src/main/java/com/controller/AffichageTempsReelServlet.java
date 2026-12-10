package com.controller;

import com.dao.IAffichageTempsReel;
import com.dao.impl.AffichageTempsReelDAO;
import com.model.PresenceTempsReel;
import com.model.SessionTempsReel;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/affichage-temps-reel")
public class AffichageTempsReelServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final IAffichageTempsReel dao = new AffichageTempsReelDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        String horaire = nettoyer(request.getParameter("horaire"));
        if (horaire == null || horaire.length() > 20) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Un horaire valide (20 caractères maximum) est obligatoire.");
            return;
        }

        try {
            SessionTempsReel session = dao.trouverSession(horaire);
            if (session == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Horaire introuvable.");
                return;
            }
            List<PresenceTempsReel> presences = dao.trouverPresences(horaire);
            int presents = dao.compterStatut(horaire, "Present");
            int absents = dao.compterStatut(horaire, "Absent");
            int retards = dao.compterStatut(horaire, "Retard");

            if ("json".equalsIgnoreCase(request.getParameter("format"))) {
                ecrireJson(response, session, presences, presents, absents, retards);
                return;
            }
            request.setAttribute("sessionTempsReel", session);
            request.setAttribute("presencesTempsReel", presences);
            request.setAttribute("presentsTempsReel", presents);
            request.setAttribute("absentsTempsReel", absents);
            request.setAttribute("retardsTempsReel", retards);
            request.getRequestDispatcher("/WEB-INF/views/affichage-temps-reel.jsp")
                    .forward(request, response);
        } catch (SQLException exception) {
            getServletContext().log("Erreur de lecture de l'affichage temps réel", exception);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible de lire les présences. Vérifiez la configuration de la base.");
        }
    }

    // Répond au navigateur avec les seules valeurs connues par la base fournie.
    private void ecrireJson(HttpServletResponse response, SessionTempsReel session,
            List<PresenceTempsReel> presences, int presents, int absents, int retards)
            throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        StringBuilder json = new StringBuilder();
        json.append("{\"horaire\":\"").append(echapper(session.getHoraire()))
                .append("\",\"codeMatiere\":\"").append(echapper(session.getCodeMatiere()))
                .append("\",\"nomMatiere\":\"").append(echapper(session.getNomMatiere()))
                .append("\",\"niveau\":\"").append(echapper(session.getNiveau()))
                .append("\",\"presents\":").append(presents)
                .append(",\"absents\":").append(absents)
                .append(",\"retards\":").append(retards)
                .append(",\"total\":").append(presences.size())
                .append(",\"dateExamen\":null,\"heureDebut\":null,\"dureeMinutes\":null")
                .append(",\"heureArriveeDisponible\":false,\"heureRemiseDisponible\":false")
                .append(",\"presences\":[");
        for (int index = 0; index < presences.size(); index++) {
            PresenceTempsReel presence = presences.get(index);
            if (index > 0) {
                json.append(',');
            }
            json.append("{\"numInscription\":\"").append(echapper(presence.getNumInscription()))
                    .append("\",\"nom\":\"").append(echapper(presence.getNom()))
                    .append("\",\"prenom\":\"").append(echapper(presence.getPrenom()))
                    .append("\",\"status\":\"").append(echapper(presence.getStatus()))
                    .append("\",\"heureArrivee\":null,\"heureRemise\":null}");
        }
        json.append("]}");
        response.getWriter().write(json.toString());
    }

    private String nettoyer(String valeur) {
        if (valeur == null) {
            return null;
        }
        String resultat = valeur.trim();
        return resultat.isEmpty() ? null : resultat;
    }

    // Protège les caractères réservés du format JSON, y compris les contrôles.
    private String echapper(String valeur) {
        if (valeur == null) {
            return "";
        }
        StringBuilder resultat = new StringBuilder();
        for (int index = 0; index < valeur.length(); index++) {
            char caractere = valeur.charAt(index);
            switch (caractere) {
                case '"' -> resultat.append("\\\"");
                case '\\' -> resultat.append("\\\\");
                case '\b' -> resultat.append("\\b");
                case '\f' -> resultat.append("\\f");
                case '\n' -> resultat.append("\\n");
                case '\r' -> resultat.append("\\r");
                case '\t' -> resultat.append("\\t");
                default -> {
                    if (caractere < 0x20) {
                        resultat.append(String.format("\\u%04x", (int) caractere));
                    } else {
                        resultat.append(caractere);
                    }
                }
            }
        }
        return resultat.toString();
    }
}
