/* Met à jour les présences sans recharger la page. */
(function () {
    "use strict";

    const corps = document.getElementById("tableauPresences");
    if (!corps) return;

    const contexte = document.body.dataset.contextPath || "";
    const horaire = document.body.dataset.horaire || "";
    const etat = document.getElementById("etatConnexion");
    const compteurTemps = document.getElementById("tempsRestant");
    const messageTemps = document.getElementById("messageCompteRebours");
    let requeteEnCours = false;
    let intervalleCompteRebours = null;

    // Le serveur doit fournir le début et la durée réels avant d'activer le timer.
    function actualiserCompteRebours(donnees) {
        if (!donnees.dateExamen || !donnees.heureDebut || !Number(donnees.dureeMinutes)) {
            compteurTemps.textContent = "Indisponible";
            messageTemps.textContent = "La date, l'heure de début et la durée ne sont pas définies dans la base fournie.";
            return;
        }
        const debut = new Date(donnees.dateExamen + "T" + donnees.heureDebut).getTime();
        const fin = debut + Number(donnees.dureeMinutes) * 60000;
        if (intervalleCompteRebours !== null) window.clearInterval(intervalleCompteRebours);
        function afficher() {
            const restant = Math.max(0, Math.floor((fin - Date.now()) / 1000));
            const heures = String(Math.floor(restant / 3600)).padStart(2, "0");
            const minutes = String(Math.floor((restant % 3600) / 60)).padStart(2, "0");
            const secondes = String(restant % 60).padStart(2, "0");
            compteurTemps.textContent = heures + ":" + minutes + ":" + secondes;
            messageTemps.textContent = restant === 0 ? "Durée de l'épreuve écoulée." : "Temps calculé à partir du début réel.";
        }
        afficher();
        intervalleCompteRebours = window.setInterval(afficher, 1000);
    }

    function ajouterCellule(ligne, texte, estFort) {
        const cellule = document.createElement("td");
        const contenu = estFort ? document.createElement("strong") : cellule;
        contenu.textContent = texte || "—";
        if (estFort) cellule.appendChild(contenu);
        ligne.appendChild(cellule);
    }

    function afficherPresences(presences) {
        corps.replaceChildren();
        if (!presences.length) {
            const ligne = document.createElement("tr");
            ligne.className = "ligne-vide";
            const cellule = document.createElement("td");
            cellule.colSpan = 5;
            cellule.textContent = "Aucune présence enregistrée pour cet horaire.";
            ligne.appendChild(cellule);
            corps.appendChild(ligne);
            return;
        }
        presences.forEach(function (presence) {
            const ligne = document.createElement("tr");
            ajouterCellule(ligne, presence.numInscription, false);
            ajouterCellule(ligne, [presence.prenom, presence.nom].filter(Boolean).join(" "), true);
            const celluleStatut = document.createElement("td");
            const badge = document.createElement("span");
            badge.className = "statut";
            badge.textContent = presence.status || "—";
            celluleStatut.appendChild(badge);
            ligne.appendChild(celluleStatut);
            ajouterCellule(ligne, presence.heureArrivee, false);
            ajouterCellule(ligne, presence.heureRemise, false);
            corps.appendChild(ligne);
        });
    }

    async function actualiser() {
        if (requeteEnCours || !horaire) return;
        requeteEnCours = true;
        try {
            const url = contexte + "/affichage-temps-reel?format=json&horaire=" + encodeURIComponent(horaire);
            const reponse = await fetch(url, { cache: "no-store", headers: { Accept: "application/json" } });
            if (!reponse.ok) throw new Error("HTTP " + reponse.status);
            const donnees = await reponse.json();
            document.getElementById("nombrePresents").textContent = donnees.presents;
            document.getElementById("nombreAbsents").textContent = donnees.absents;
            document.getElementById("nombreRetards").textContent = donnees.retards;
            document.getElementById("nombreTotal").textContent = donnees.total + " étudiant(s)";
            afficherPresences(Array.isArray(donnees.presences) ? donnees.presences : []);
            actualiserCompteRebours(donnees);
            etat.textContent = "Mis à jour";
            etat.classList.remove("error");
        } catch (erreur) {
            etat.textContent = "Connexion indisponible";
            etat.classList.add("error");
            console.error("Actualisation SKANEO impossible :", erreur);
        } finally {
            requeteEnCours = false;
        }
    }

    actualiser();
    window.setInterval(actualiser, 5000);
})();
