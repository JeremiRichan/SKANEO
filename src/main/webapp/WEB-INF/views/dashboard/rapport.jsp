<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Rapport d'examen</title>

    <link rel="stylesheet"
        href="${pageContext.request.contextPath}/assets/css/rapport.css">
</head>

<body>

<div class="page-container">

    <!-- BARRE DE NAVIGATION -->

    <header class="navbar">

        <h1>Gestion d'examen</h1>

        <nav>
            <a href="${pageContext.request.contextPath}/dashboard.jsp">
                Accueil
            </a>

            <a href="#" class="active">
                Rapports
            </a>
        </nav>

    </header>


    <main>

        <section class="card details-card">

            <h2>Rapport d'examen</h2>

            <!-- MATIERE SELECTIONNEE -->

            <h3>
                <c:out value="${nomMatiere}" />
            </h3>


            <!-- CAS 1 : AUCUN EXAMEN -->

            <c:if test="${empty rapport}">

                <div class="empty-message">

                    <h3>Aucun rapport disponible</h3>

                    <p>
                        Aucun examen n'a encore été enregistré
                        pour cette matière.
                    </p>

                </div>

            </c:if>


            <!-- CAS 2 : EXAMEN DISPONIBLE -->

            <c:if test="${not empty rapport}">

                <section class="information-grid">

                    <div>
                        <strong>Niveau :</strong>
                        <c:out value="${rapport.niveau}" />
                    </div>

                    <div>
                        <strong>Semestre :</strong>
                        <c:out value="${rapport.semestre}" />
                    </div>

                    <div>
                        <strong>Matière :</strong>
                        <c:out value="${rapport.matiere}" />
                    </div>

                    <div>
                        <strong>Date :</strong>
                        <c:out value="${rapport.dateExamen}" />
                    </div>

                    <div>
                        <strong>Durée :</strong>
                        <c:out value="${rapport.duree}" /> minutes
                    </div>

                    <div>
                        <strong>Statut :</strong>
                        <c:out value="${rapport.statut}" />
                    </div>

                </section>


                <!-- STATISTIQUES -->

                <section class="statistics">

                    <div class="stat-card">
                        <p>Total étudiants</p>
                        <h2>${rapport.totalEtudiants}</h2>
                    </div>

                    <div class="stat-card">
                        <p>Présents</p>
                        <h2>${rapport.totalPresents}</h2>
                    </div>

                    <div class="stat-card">
                        <p>Absents</p>
                        <h2>${rapport.totalAbsents}</h2>
                    </div>

                    <div class="stat-card">
                        <p>Feuilles remises</p>
                        <h2>${rapport.totalRemises}</h2>
                    </div>

                </section>


                <!-- TABLEAU DES ETUDIANTS -->

                <section class="card details-card">

                    <h3>Détails de la session</h3>

                    <table>

                        <thead>

                            <tr>
                                <th>Étudiant</th>
                                <th>Statut</th>
                                <th>Heure d'arrivée</th>
                                <th>Heure de remise</th>
                            </tr>

                        </thead>

                        <tbody>

                            <c:forEach var="etudiant" items="${etudiants}">

                                <tr>

                                    <td>
                                        <c:out value="${etudiant.nom}" />
                                    </td>

                                    <td>
                                        <c:out value="${etudiant.statut}" />
                                    </td>

                                    <td>
                                        <c:out value="${etudiant.heureArrivee}" />
                                    </td>

                                    <td>
                                        <c:out value="${etudiant.heureRemise}" />
                                    </td>

                                </tr>

                            </c:forEach>

                        </tbody>

                    </table>


                    <c:if test="${empty etudiants}">

                        <p>Aucun étudiant enregistré pour cette session.</p>

                    </c:if>

                </section>


                <!-- TELECHARGEMENT PDF -->

                <button type="button"
                    onclick="telechargerPDF()">

                    Télécharger le PDF

                </button>

            </c:if>

        </section>

    </main>

</div>

<script src="${pageContext.request.contextPath}/assets/js/rapport.js">
</script>

</body>

</html>