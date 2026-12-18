<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ page import="java.util.List" %>
<%@ page import="com.model.CopieExamen" %>
<%@ page import="com.model.Examen" %>
<%!
    private String html(String v) {
        if (v == null || v.isEmpty()) return "";
        return v.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
%>
<%
    String erreur = (String) request.getAttribute("erreur");
    String message = (String) request.getAttribute("message");
    List<Examen> epreuves = (List<Examen>) request.getAttribute("epreuves");
    String badgeChoisi = (String) request.getAttribute("badgeChoisi");
    String csrf = (String) request.getAttribute("csrf");
    CopieExamen copie = (CopieExamen) request.getAttribute("copie");
    String qrPng = (String) request.getAttribute("qrPng");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Copie d’examen · ExamQR</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/presence.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/examqr.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/gabarit-copie-v1.css">
    <% if (qrPng != null && !qrPng.isEmpty()) { %>
        <script src="${pageContext.request.contextPath}/assets/js/examqr.js" defer></script>
    <% } %>
</head>
<body>
    <header>
        <a class="logo" href="${pageContext.request.contextPath}/">SKANEO</a>
        <a href="${pageContext.request.contextPath}/examqr/">Scanner le prochain badge ou la prochaine copie</a>
    </header>
    <main>
        <h1 class="hors-impression">Copie d’examen</h1>

        <%-- Message d'erreur (rouge) --%>
        <% if (erreur != null && !erreur.isEmpty()) { %>
            <p class="examqr-notification examqr-erreur hors-impression" role="alert">
                <%= html(erreur) %>
            </p>
        <% } %>

        <%-- Message d'information (vert) --%>
        <% if (message != null && !message.isEmpty()) { %>
            <p class="examqr-notification hors-impression" role="status">
                <%= html(message) %>
            </p>
        <% } %>

        <%-- Cas 1 : plusieurs épreuves ouvertes -> l'opérateur doit choisir --%>
        <% if (epreuves != null && !epreuves.isEmpty()) { %>
            <section class="examqr-panneau examqr-choix hors-impression" aria-labelledby="choix-titre">
                <h2 id="choix-titre">Choisir l’épreuve</h2>
                <p class="examqr-aide">Cet étudiant est inscrit à plusieurs épreuves ouvertes. Choisissez la bonne.</p>
                <form method="post" action="<%= ctx %>/examqr/" autocomplete="off">
                    <input type="hidden" name="csrf" value="<%= html(csrf) %>">
                    <input type="hidden" name="action" value="generer">
                    <input type="hidden" name="badge" value="<%= html(badgeChoisi) %>">
                    <label for="examenId">Épreuve</label>
                    <select id="examenId" name="examenId" required>
                        <% for (Examen epreuve : epreuves) { %>
                            <option value="<%= epreuve.id() %>">
                                <%= html(epreuve.matiere()) %> —
                                <%= html(epreuve.session()) %> (<%= html(String.valueOf(epreuve.date())) %>)
                            </option>
                        <% } %>
                    </select>
                    <div class="examqr-actions">
                        <button class="examqr-principal" type="submit">Préparer cette feuille</button>
                    </div>
                </form>
            </section>
        <% } %>

        <%-- Cas 2 : une copie est trouvée / créée / vérifiée --%>
        <% if (copie != null) { %>
            <div class="examqr-grille">
                <section class="examqr-panneau hors-impression" aria-labelledby="infos-titre">
                    <h2 id="infos-titre">Informations de la copie</h2>
                    <dl class="examqr-infos">
                        <div><dt>Étudiant</dt>
                             <dd><%= html(copie.prenom()) %> <%= html(copie.nom()) %></dd></div>
                        <div><dt>N° d’inscription</dt><dd><%= html(copie.numInscription()) %></dd></div>
                        <div><dt>Matière</dt><dd><%= html(copie.examen().matiere()) %></dd></div>
                        <div><dt>Date / session</dt>
                             <dd><%= html(String.valueOf(copie.examen().date())) %> — <%= html(copie.examen().session()) %></dd></div>
                        <div><dt>Statut</dt><dd><%= html(copie.statut().libelle()) %></dd></div>
                        <div><dt>Version QR</dt><dd><%= copie.versionQr() %></dd></div>
                    </dl>

                    <%-- Confirmer l'impression : visible quand la copie attend d'être imprimée --%>
                    <% if (copie.impressionEnAttente()) { %>
                        <form method="post" action="<%= ctx %>/examqr/" class="examqr-reimpression" autocomplete="off">
                            <input type="hidden" name="csrf" value="<%= html(csrf) %>">
                            <input type="hidden" name="action" value="confirmer-impression">
                            <input type="hidden" name="copieId" value="<%= copie.id() %>">
                            <input type="hidden" name="versionQr" value="<%= copie.versionQr() %>">
                            <p class="examqr-aide">Après la sortie papier, confirmez l’impression.</p>
                            <button type="submit">Confirmer l’impression</button>
                        </form>
                    <% } %>

                    <%-- Réimpression : autorisée seulement si la copie est en attente ou imprimée --%>
                    <% if (copie.reimprimable()) { %>
                        <form method="post" action="<%= ctx %>/examqr/" class="examqr-reimpression" autocomplete="off">
                            <input type="hidden" name="csrf" value="<%= html(csrf) %>">
                            <input type="hidden" name="action" value="reimprimer">
                            <input type="hidden" name="copieId" value="<%= copie.id() %>">
                            <input type="hidden" name="versionQr" value="<%= copie.versionQr() %>">
                            <label class="examqr-confirmation">
                                <input type="checkbox" name="confirmation" required>
                                Je confirme la réimpression (l’ancien QR sera remplacé).
                            </label>
                            <button type="submit">Réimprimer (nouveau QR)</button>
                        </form>
                    <% } %>
                </section>

                <%-- La feuille imprimable n'est affichée que quand un QR vient d'être généré --%>
                <% if (qrPng != null && !qrPng.isEmpty()) { %>
                    <section class="examqr-panneau examqr-feuille" aria-labelledby="feuille-titre" data-gabarit="SKC-A4-v1">
                        <span class="examqr-repere hg" aria-hidden="true"></span>
                        <span class="examqr-repere hd" aria-hidden="true"></span>
                        <span class="examqr-repere bg" aria-hidden="true"></span>
                        <span class="examqr-repere bd" aria-hidden="true"></span>

                        <div class="examqr-entete-feuille">
                            <div>
                                <h2 id="feuille-titre">Feuille d’examen</h2>
                                <p><%= html(copie.examen().matiere()) %></p>
                                <p><%= html(String.valueOf(copie.examen().date())) %> — <%= html(copie.examen().session()) %></p>
                            </div>
                            <img src="<%= html(qrPng) %>" alt="QR Code de la copie" width="420" height="420">
                        </div>

                        <p class="examqr-modele">Modèle : SKC-A4-v1</p>

                        <form id="notation-feuille" autocomplete="off">
                            <p id="consigne-note" class="examqr-consigne">Note sur 20 : entourer un seul nombre</p>
                            <div class="examqr-bareme" role="group" aria-labelledby="consigne-note">
                                <% for (int note = 1; note <= 20; note++) { %>
                                    <label>
                                        <span class="examqr-numero"><%= note %></span>
                                        <input type="radio" name="note" value="<%= note %>">
                                    </label>
                                <% } %>
                            </div>
                            <button type="reset" class="examqr-effacer-note hors-impression">Effacer la note</button>
                        </form>
                    </section>
                <% } %>
            </div>

            <% if (qrPng != null && !qrPng.isEmpty()) { %>
                <div class="examqr-actions hors-impression">
                    <button class="examqr-principal" id="imprimer-feuille" type="button">Imprimer la feuille</button>
                </div>
            <% } %>
        <% } %>
    </main>
</body>
</html>
