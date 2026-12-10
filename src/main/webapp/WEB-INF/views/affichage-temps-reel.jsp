<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.model.SessionTempsReel" %>
<%@ page import="com.model.PresenceTempsReel" %>
<%!
    // Échappement des valeurs avant insertion dans le HTML.
    private String html(String valeur) {
        if (valeur == null || valeur.isEmpty()) return "—";
        return valeur.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
%>
<%
    SessionTempsReel sessionTempsReel = (SessionTempsReel) request.getAttribute("sessionTempsReel");
    List<PresenceTempsReel> presences = (List<PresenceTempsReel>) request.getAttribute("presencesTempsReel");
    int presents = (Integer) request.getAttribute("presentsTempsReel");
    int absents = (Integer) request.getAttribute("absentsTempsReel");
    int retards = (Integer) request.getAttribute("retardsTempsReel");
    String contextPath = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="theme-color" content="#f5f7fb">
    <title>SKANEO — Suivi de l'examen</title>
    <link rel="stylesheet" href="<%= contextPath %>/assets/css/affichage-temps-reel.css">
    <script src="<%= contextPath %>/assets/js/affichage-temps-reel.js" defer></script>
</head>
<body data-context-path="<%= html(contextPath) %>" data-horaire="<%= html(sessionTempsReel.getHoraire()) %>">
<header class="entete">
    <a class="logo" href="<%= contextPath %>/">SKANEO</a>
    <div class="etat-en-direct"><span class="point" aria-hidden="true"></span> Suivi en direct
        <span id="etatConnexion" role="status">Chargement…</span>
    </div>
</header>
<main class="conteneur">
    <section class="banniere-examen" aria-labelledby="titre-examen">
        <p class="petit-titre">SUIVI DE L'ÉPREUVE</p>
        <h1 id="titre-examen"><%= html(sessionTempsReel.getNomMatiere()) %></h1>
        <div class="informations-examen">
            <span>Mention : <strong><%= html(sessionTempsReel.getMention()) %></strong></span>
            <span>Niveau : <strong><%= html(sessionTempsReel.getNiveau()) %></strong></span>
            <span>Matière : <strong><%= html(sessionTempsReel.getNomMatiere()) %></strong></span>
            <span>Date : <strong><%= html(sessionTempsReel.getDateExamen()) %></strong></span>
            <span>Début : <strong><%= html(sessionTempsReel.getHeureDebut()) %></strong></span>
            <span>Durée : <strong><%= sessionTempsReel.getDureeMinutes() == null ? "Non renseignée" : sessionTempsReel.getDureeMinutes() + " min" %></strong></span>
            <span>Référence horaire : <strong><%= html(sessionTempsReel.getHoraire()) %></strong></span>
        </div>
    </section>

    <section class="statistiques" aria-label="Statistiques de présence">
        <article class="carte-statistique temps">
            <span>Compte à rebours</span>
            <strong id="tempsRestant" aria-live="off">Indisponible</strong>
            <small id="messageCompteRebours">La date, l'heure de début et la durée ne sont pas définies dans la base fournie.</small>
        </article>
        <article class="carte-statistique">
            <span>Présents</span><strong id="nombrePresents"><%= presents %></strong>
        </article>
        <article class="carte-statistique">
            <span>Absents enregistrés</span><strong id="nombreAbsents"><%= absents %></strong>
        </article>
        <article class="carte-statistique">
            <span>Retards</span><strong id="nombreRetards"><%= retards %></strong>
        </article>
        <article class="carte-statistique remis">
            <span>Feuilles remises</span><strong>Indisponible</strong>
            <small>Aucune donnée de remise dans les tables PostgreSQL fournies.</small>
        </article>
    </section>

    <p class="limite-donnees">
        La liste ci-dessous comprend les étudiants ayant une ligne dans <code>presences</code> pour cet horaire.
        Les heures d'arrivée et de remise ne sont pas stockées. Les étudiants sans ligne de présence ne peuvent pas être identifiés.
    </p>
    <section class="carte-tableau" aria-labelledby="titre-liste">
        <div class="titre-tableau">
            <div><p class="petit-titre">PRÉSENCES ENREGISTRÉES</p><h2 id="titre-liste">Étudiants</h2></div>
            <span id="nombreTotal"><%= presences.size() %> étudiant(s)</span>
        </div>
        <div class="tableau-defilant">
            <table>
                <thead><tr>
                    <th scope="col">N° d'inscription</th><th scope="col">Nom complet</th>
                    <th scope="col">Statut</th><th scope="col">Heure d'arrivée</th>
                    <th scope="col">Heure de remise</th>
                </tr></thead>
                <tbody id="tableauPresences">
                <% for (PresenceTempsReel presence : presences) { %>
                    <tr>
                        <td><%= html(presence.getNumInscription()) %></td>
                        <td><strong><%= html(presence.getPrenom()) %> <%= html(presence.getNom()) %></strong></td>
                        <td><span class="statut"><%= html(presence.getStatus()) %></span></td>
                        <td>—</td><td>—</td>
                    </tr>
                <% } %>
                <% if (presences.isEmpty()) { %>
                    <tr class="ligne-vide"><td colspan="5">Aucune présence enregistrée pour cet horaire.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </section>
</main>
</body>
</html>
