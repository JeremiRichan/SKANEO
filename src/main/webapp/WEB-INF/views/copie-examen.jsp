<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Copie d’examen · ExamQR</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/presence.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/examqr.css">
    <c:if test="${not empty qrPng}">
        <script src="${pageContext.request.contextPath}/assets/js/examqr.js" defer></script>
    </c:if>
</head>
<body>
    <header>
        <a class="logo" href="${pageContext.request.contextPath}/">SKANEO</a>
        <a href="${pageContext.request.contextPath}/examqr/">Scanner le prochain badge ou la prochaine copie</a>
    </header>
    <main>
        <h1 class="hors-impression">Copie d’examen</h1>
        <c:if test="${not empty erreur}">
            <p class="examqr-notification examqr-erreur hors-impression" role="alert"><c:out value="${erreur}" /></p>
        </c:if>
        <c:if test="${not empty message}">
            <p class="examqr-notification hors-impression" role="status"><c:out value="${message}" /></p>
        </c:if>
        <c:if test="${not empty epreuves}">
            <form class="examqr-panneau examqr-choix hors-impression" method="post" action="${pageContext.request.contextPath}/examqr/">
                <input type="hidden" name="csrf" value="${csrf}">
                <input type="hidden" name="matricule" value="<c:out value='${matriculeLu}'/>">
                <label for="epreuve">Épreuve de <c:out value="${matriculeLu}"/></label>
                <select id="epreuve" name="examen" required>
                    <option value="">Choisir l’épreuve</option>
                    <c:forEach items="${epreuves}" var="epreuve">
                        <option value="${epreuve.id()}"><c:out value="${epreuve.matiere()}"/> · <c:out value="${epreuve.date()}"/> · <c:out value="${epreuve.session()}"/> (n° ${epreuve.id()})</option>
                    </c:forEach>
                </select>
                <button name="action" value="generer">Générer la feuille</button>
            </form>
        </c:if>
        <c:if test="${not empty copie}">
            <div class="examqr-grille">
                <section class="examqr-panneau hors-impression" aria-labelledby="infos-titre">
                    <h2 id="infos-titre">Informations de la copie</h2>
                    <dl class="examqr-infos">
                        <div><dt>Étudiant</dt><dd><c:out value="${copie.prenom()}" /> <c:out value="${copie.nom()}" /></dd></div>
                        <div><dt>N° d’inscription</dt><dd><c:out value="${copie.numInscription()}" /></dd></div>
                        <div><dt>Épreuve n° ${copie.examen().id()}</dt><dd><c:out value="${copie.examen().matiere()}" /> · <c:out value="${copie.examen().date()}" /> · <c:out value="${copie.examen().session()}" /></dd></div>
                        <div><dt>Statut</dt><dd><c:out value="${copie.statut().libelle()}" /></dd></div>
                        <div><dt>Version du QR Code</dt><dd>${copie.versionQr()}</dd></div>
                    </dl>
                </section>
                <c:if test="${not empty qrPng}">
                    <section class="examqr-panneau examqr-feuille" aria-labelledby="feuille-titre">
                        <div class="examqr-entete-feuille">
                            <div>
                                <h2 id="feuille-titre"><c:out value="${copie.examen().matiere()}" /></h2>
                                <p><c:out value="${copie.examen().date()}" /> · <c:out value="${copie.examen().session()}" /></p>
                            </div>
                            <img src="${qrPng}" alt="QR Code de la copie" width="420" height="420">
                        </div>
                        <form id="notation-feuille" autocomplete="off">
                            <fieldset>
                                <legend>Note sur 20</legend>
                                <div class="examqr-bareme">
                                    <c:forEach var="note" begin="1" end="20">
                                        <label>
                                            ${note}
                                            <input type="radio" name="note" value="${note}">
                                        </label>
                                    </c:forEach>
                                </div>
                            </fieldset>
                            <button type="reset" class="examqr-effacer-note hors-impression">Effacer la note</button>
                        </form>
                    </section>
                </c:if>
            </div>
            <c:if test="${verification and copie.reimprimable()}">
                <form class="hors-impression" action="${pageContext.request.contextPath}/examqr/" method="post">
                    <input type="hidden" name="csrf" value="${csrf}">
                    <input type="hidden" name="examen" value="${copie.examen().id()}">
                    <input type="hidden" name="matricule" value="<c:out value='${copie.numInscription()}'/>">
                    <button name="action" value="rechercher">Gérer l’impression de cette copie</button>
                </form>
            </c:if>
            <c:if test="${not verification and copie.reimprimable()}">
                <section class="examqr-panneau hors-impression" aria-labelledby="impression-titre">
                    <h2 id="impression-titre">Impression</h2>
                    <c:if test="${copie.impressionEnAttente()}">
                        <form action="${pageContext.request.contextPath}/examqr/" method="post" autocomplete="off">
                            <input type="hidden" name="csrf" value="${csrf}">
                            <input type="hidden" name="copie" value="${copie.id()}">
                            <input type="hidden" name="version" value="${copie.versionQr()}">
                            <div class="examqr-actions">
                                <c:if test="${not empty qrPng}">
                                    <button class="examqr-principal" id="imprimer-feuille" type="button">Imprimer la feuille</button>
                                </c:if>
                                <button name="action" value="confirmer-impression">Confirmer l’impression</button>
                            </div>
                            <p class="examqr-aide">Confirmez après avoir récupéré la feuille imprimée pour cette version.</p>
                        </form>
                    </c:if>
                    <form class="examqr-reimpression" action="${pageContext.request.contextPath}/examqr/" method="post" autocomplete="off">
                        <input type="hidden" name="csrf" value="${csrf}">
                        <input type="hidden" name="copie" value="${copie.id()}">
                        <input type="hidden" name="version" value="${copie.versionQr()}">
                        <label class="examqr-confirmation">
                            <input type="checkbox" name="confirmation" value="oui" required>
                            Je confirme le remplacement du QR Code. L’ancien code deviendra invalide.
                        </label>
                        <button name="action" value="reimprimer">Générer un QR Code de remplacement</button>
                    </form>
                </section>
            </c:if>
        </c:if>
    </main>
</body>
</html>
