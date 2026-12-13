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
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/gabarit-copie-v1.css">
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
        <c:if test="${not empty feuille}">
            <div class="examqr-grille">
                <section class="examqr-panneau hors-impression" aria-labelledby="infos-titre">
                    <h2 id="infos-titre">Informations du badge</h2>
                    <dl class="examqr-infos">
                        <div><dt>Étudiant</dt><dd><c:out value="${feuille.identite()}" /></dd></div>
                        <div><dt>N° d’inscription</dt><dd><c:out value="${feuille.numInscription()}" /></dd></div>
                        <div><dt>Niveau</dt><dd><c:out value="${feuille.niveau()}" /></dd></div>
                    </dl>
                    <p>Les copies restent disponibles pendant cette session du navigateur.</p>
                </section>
                <c:if test="${not empty qrPng}">
                    <section class="examqr-panneau examqr-feuille" aria-labelledby="feuille-titre" data-gabarit="SKC-A4-v1">
					
					    <!-- Repères utilisés pour le futur redressement de la photo. -->
					    <span class="examqr-repere hg" aria-hidden="true"></span>
					    <span class="examqr-repere hd" aria-hidden="true"></span>
					    <span class="examqr-repere bg" aria-hidden="true"></span>
					    <span class="examqr-repere bd" aria-hidden="true"></span>
					
					    <div class="examqr-entete-feuille">
					        <div>
					            <h2 id="feuille-titre">Feuille d’examen</h2>
					            <p><c:out value="${feuille.date()}" /></p>
					        </div>
					
					        <img src="${qrPng}"
					             alt="QR Code de la copie"
					             width="420"
					             height="420">
					    </div>
					
					    <p class="examqr-modele">Modèle : SKC-A4-v1</p>
					
					    <form id="notation-feuille" autocomplete="off">
					        <p id="consigne-note" class="examqr-consigne">
					            Note sur 20 : entourer un seul nombre
					        </p>
					
					        <div class="examqr-bareme"
					             role="group"
					             aria-labelledby="consigne-note">
					
					            <c:forEach var="note" begin="1" end="20">
					                <label>
					                    <span class="examqr-numero">${note}</span>
					                    <input type="radio" name="note" value="${note}">
					                </label>
					            </c:forEach>
					        </div>
					
					        <button type="reset"
					                class="examqr-effacer-note hors-impression">
					            Effacer la note
					        </button>
					    </form>
					</section>
                </c:if>
            </div>
            <div class="examqr-actions hors-impression">
                <button class="examqr-principal" id="imprimer-feuille" type="button">Imprimer la feuille</button>
            </div>
        </c:if>
    </main>
</body>
</html>
