

(function () {

    "use strict";

      //RECUPERATION DES ELEMENTS HTML
    const listeNiveaux = document.getElementById("listeNiveaux");

    const sectionSemestres = document.getElementById("sectionSemestres");

    const listeSemestres = document.getElementById("listeSemestres");

    const sectionMatieres = document.getElementById("sectionMatieres");

    const listeMatieres = document.getElementById("listeMatieres");

    const titreMatieres = document.getElementById("titreMatieres");

    const contextPath = document.body.dataset.contextPath || "";


      //VARIABLES DE SELECTION

    let niveauSelectionne = "";

    let semestreSelectionne = "";

	
       //SEMESTRES PAR NIVEAU
    const semestresParNiveau = {
        L1: [1, 2],
        L2: [3, 4],
        L3: [5, 6],
        M1: [7, 8],
        M2: [9, 10]
    };

	
      // MATIERES PAR SEMESTRE
    const matieresParSemestre = {

        1: [
            "Mathématiques générales",
            "Techniques de communication",
            "Base de la programmation",
            "Prise en main Unix / Linux",
            "Physique"
        ],

        2: [
            "Mathématiques appliquées à l'informatique",
            "Combinatoire et probabilité",
            "Communication audio-visuel",
            "Langage C",
            "Linux et logiciel",
            "Électromécanique"
        ],

        3: [
            "Fabrication numérique",
            "Architecture réseau et système",
            "Langues et entrepreneuriat",
            "Probabilités et statistiques",
            "Architecture des ordinateurs"
        ],

        4: [
            "Réseau, système et base de données",
            "Programmation orientée objet",
            "Comptabilité et management",
            "Web et multimédia",
            "Probabilité et statistiques"
        ],

        5: [
            "Mathématiques",
            "Études des probabilités et des statistiques",
            "Développement informatique",
            "Synthèse informatique",
            "Architecture machine",
            "Économie",
            "Langues"
        ],

        6: [
            "Technologie web",
            "Économie",
            "Langues",
            "Mathématiques",
            "Développement",
            "Synthèse informatique",
            "Probabilités"
        ],

        7: [
            "Conception et fabrication",
            "Langues et entrepreneuriat",
            "Apprentissage statistique",
            "Outils mathématiques",
            "Système d'information"
        ],

        8: [
            "Management d'entreprise",
            "Calcul et simulation",
            "Fabrication numérique",
            "Data science",
            "Programmation par contraintes",
            "Algorithmique"
        ],

        9: [
            "Simulation numérique",
            "Sécurité numérique",
            "Traitement d'information",
            "Imagerie",
            "Intelligence artificielle",
            "Algorithmique"
        ],

        10: [
            "Stage et mémoire"
        ]

    };


   
       //SELECTION DU NIVEAU

    function choisirNiveau(niveau) 
	{
        niveauSelectionne = niveau;
        semestreSelectionne = "";
		
        // Enlever la sélection des autres niveaux
        const boutons = listeNiveaux.querySelectorAll(".bouton-niveau");

        boutons.forEach(function (bouton) {

            bouton.classList.remove("selectionne");

        });


        // Activer le bouton choisi
        const boutonActuel = listeNiveaux.querySelector(
            '[data-niveau="' + niveau + '"]'
        );

        boutonActuel.classList.add("selectionne");


        // Afficher les semestres
        sectionSemestres.hidden = false;


        // Cacher les anciennes matières
        sectionMatieres.hidden = true;


        // Vider les anciens semestres
        listeSemestres.innerHTML = "";


        // Récupérer les semestres du niveau
        const semestres = semestresParNiveau[niveau];


        // Créer un bouton pour chaque semestre
        semestres.forEach(function (semestre) {

            const bouton = document.createElement("button");

            bouton.type = "button";

            bouton.className = "bouton-semestre";

            bouton.textContent = "Semestre " + semestre;


            bouton.addEventListener("click", function () {

                choisirSemestre(semestre);

            });


            listeSemestres.appendChild(bouton);

        });

    }


   
       //SELECTION DU SEMESTRE
    function choisirSemestre(semestre) {

        semestreSelectionne = semestre;


        // Afficher les matières
        sectionMatieres.hidden = false;


        // Modifier le titre
        titreMatieres.textContent =
            "Matières · " + niveauSelectionne
            + " · Semestre " + semestre;


        // Vider les anciennes matières
        listeMatieres.innerHTML = "";


        // Récupérer les matières du semestre
        const matieres = matieresParSemestre[semestre];


        // Créer un bouton pour chaque matière
        matieres.forEach(function (matiere) {

            const bouton = document.createElement("button");

            bouton.type = "button";

            bouton.className = "bouton-matiere";


            // Icône du document
            const icone = document.createElement("span");

            icone.className = "icone-matiere";

            icone.textContent = "▤";


            // Zone contenant le nom de la matière
            const informations = document.createElement("span");

            informations.className = "informations-matiere";


            const nom = document.createElement("strong");

            nom.textContent = matiere;


            const description = document.createElement("small");

            description.textContent = "Voir le rapport";


            informations.appendChild(nom);

            informations.appendChild(description);


            // Flèche
            const fleche = document.createElement("span");

            fleche.className = "fleche-matiere";

            fleche.textContent = "›";


            // Ajouter les éléments dans le bouton
            bouton.appendChild(icone);

            bouton.appendChild(informations);

            bouton.appendChild(fleche);


            // Action au clic
            bouton.addEventListener("click", function () {

                ouvrirRapport(matiere);

            });


            listeMatieres.appendChild(bouton);

        });


        // Afficher le semestre sélectionné
        const boutons = listeSemestres.querySelectorAll(".bouton-semestre");

        boutons.forEach(function (bouton) {

            bouton.classList.remove("selectionne");

            if (bouton.textContent === "Semestre " + semestre) {

                bouton.classList.add("selectionne");

            }

        });

    }


       // OUVERTURE DU RAPPORT
    function ouvrirRapport(matiere) {

        const adresse = contextPath + "/dashboard.jsp?vue=rapport"

            + "&niveau=" + encodeURIComponent(niveauSelectionne)
            + "&semestre=" + encodeURIComponent(semestreSelectionne)
            + "&matiere=" + encodeURIComponent(matiere);

        // Rediriger vers la page du rapport
        window.location.href = adresse;

    }


  
       //DETECTION DU CLIC SUR UN NIVEAU

    listeNiveaux.addEventListener("click", function (evenement) {

        const bouton = evenement.target.closest("[data-niveau]");

        if (bouton === null) {
            return;
        }

        const niveau = bouton.dataset.niveau;

        choisirNiveau(niveau);

    });


})();