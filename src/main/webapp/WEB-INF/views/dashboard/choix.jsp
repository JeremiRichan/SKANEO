<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<%
    String contextPath = request.getContextPath();
%>

<!DOCTYPE html>
<html lang="fr">

<head>

    <meta charset="UTF-8">

    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Rapports d'examen</title>

    <link rel="stylesheet"
          href="<%= contextPath %>/assets/css/dashboard.css">

    <script src="<%= contextPath %>/assets/js/choix.js" defer></script>

</head>

<body data-context-path="<%= contextPath %>">


    <main class="conteneur">

        <section class="carte-principale">

            <div class="introduction">

                <h2>Rapports d'examen</h2>

                <p>
                    Choisissez le niveau, semestre,la matière pour ouvrir son rapport.
                </p>

            </div>


            <!-- NIVEAU -->
            <section class="etape">

                <div class="titre-etape">

                    <span class="numero">1</span>

                    <h3>Niveau</h3>

                </div>


                <div class="liste-niveaux" id="listeNiveaux">

                    <button type="button"
                            class="bouton-niveau"
                            data-niveau="L1">

                        <strong>L1</strong>

                        <small>Semestres 1 – 2</small>

                    </button>


                    <button type="button"
                            class="bouton-niveau"
                            data-niveau="L2">

                        <strong>L2</strong>

                        <small>Semestres 3 – 4</small>

                    </button>


                    <button type="button"
                            class="bouton-niveau"
                            data-niveau="L3">

                        <strong>L3</strong>

                        <small>Semestres 5 – 6</small>

                    </button>


                    <button type="button"
                            class="bouton-niveau"
                            data-niveau="M1">

                        <strong>M1</strong>

                        <small>Semestres 7 – 8</small>

                    </button>


                    <button type="button"
                            class="bouton-niveau"
                            data-niveau="M2">

                        <strong>M2</strong>

                        <small>Semestres 9 – 10</small>

                    </button>

                </div>

            </section>


            <!--SEMESTRE -->
            <section class="etape" id="sectionSemestres" hidden>

                <div class="titre-etape">

                    <span class="numero">2</span>

                    <h3>Semestre</h3>

                </div>


                <div class="liste-semestres" id="listeSemestres">

        
                </div>

            </section>


            <!-- MATIERES -->
            <section class="etape" id="sectionMatieres" hidden>

                <div class="titre-etape">

                    <span class="numero">3</span>

                    <h3 id="titreMatieres">
                        Matières
                    </h3>

                </div>


                <div class="liste-matieres" id="listeMatieres">


                </div>

            </section>

        </section>

    </main>

</body>

</html>