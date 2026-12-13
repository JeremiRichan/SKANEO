
// Récupération des éléments HTML utilisés dans la page.
const themeBouton = document.getElementById("theme-bouton");
const cameraBouton = document.getElementById("camera-bouton");
const video = document.getElementById("camera-video");
const cameraAttente = document.getElementById("camera-attente");
const cameraMessage = document.getElementById("camera-message");
const presenceStatut = document.getElementById("presence-statut");
const remiseStatut = document.getElementById("remise-statut");
const remiseHeure = document.getElementById("remise-heure");
const resultatMessage = document.getElementById("resultat-message");
const copiesAcceptees = document.getElementById("copies-acceptees");
const copiesRefusees = document.getElementById("copies-refusees");

// Création d'un canvas temporaire pour capturer les images de la caméra.
const canvas = document.createElement("canvas");
const contexte = canvas.getContext("2d", { willReadFrequently: true });

// Stocke les tokens déjà comptabilisés pour éviter les doublons.
const tokensComptes = new Set();

// Variables utilisées pour gérer la caméra et le fonctionnement du scanner.
let fluxCamera = null;
let animationScan = null;
let scanEnCours = false;
let traitementEnCours = false;
let dernierQrDetecte = null;
let dernierQrVu = 0;
let derniereCapture = 0;

// Adresse de la future Servlet chargée de vérifier la remise des copies.
const URL_VERIFICATION_COPIE = null;

// Délai entre deux analyses d'image et délai avant de réactiver un QR détecté.
const INTERVALLE_SCAN = 150;
const DELAI_REARMEMENT_QR = 700;


// Bascule entre le thème jour et le thème nuit.
themeBouton.addEventListener("click", function () 
{
    const modeNuit = document.body.classList.toggle("mode-nuit");
    themeBouton.setAttribute("aria-label",
        modeNuit ? "Activer le mode jour" : "Activer le mode nuit");
    themeBouton.setAttribute("aria-pressed", String(modeNuit));
});


// Arrête la caméra et réinitialise les éléments de l'interface.
function arreterCamera() {
    scanEnCours = false;

    // Annule la boucle de scan si elle est active.
    if (animationScan !== null) {
        window.cancelAnimationFrame(animationScan);
        animationScan = null;
    }

    // Arrête toutes les pistes du flux vidéo.
    if (fluxCamera) {
        fluxCamera.getTracks().forEach(function (piste) {
            piste.stop();
        });
        fluxCamera = null;
    }

    // Réinitialise l'affichage de la caméra.
    video.srcObject = null;
    video.hidden = true;
    cameraAttente.hidden = false;
    cameraBouton.textContent = "Activer la caméra";
    cameraBouton.setAttribute("aria-pressed", "false");
    cameraMessage.textContent = "Activer la caméra pour scanner une copie";

    // Réinitialise les informations du dernier QR détecté.
    dernierQrDetecte = null;
    dernierQrVu = 0;
    derniereCapture = 0;
}


// Active ou arrête la caméra selon son état actuel.
cameraBouton.addEventListener("click", async function () {
    if (fluxCamera) {
        arreterCamera();
        return;
    }

    // Vérifie si le navigateur permet d'accéder à la caméra.
    if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
        cameraMessage.textContent = "Caméra indisponible sur ce navigateur.";
        return;
    }

    cameraBouton.disabled = true;
    cameraMessage.textContent = "Autorisation de la caméra en cours...";

    try {
        // Demande l'accès à la caméra arrière du périphérique.
        fluxCamera = await navigator.mediaDevices.getUserMedia({
            video: { facingMode: "environment" },
            audio: false
        });

        // Affiche le flux vidéo dans l'élément HTML.
        video.srcObject = fluxCamera;
        video.hidden = false;
        cameraAttente.hidden = true;
        await video.play();

        cameraBouton.textContent = "Arrêter la caméra";
        cameraBouton.setAttribute("aria-pressed", "true");
        cameraMessage.textContent = "Caméra active. Scannez le QR code de la copie.";

        // Démarre l'analyse répétée des images pour détecter les QR codes.
        scanEnCours = true;
        animationScan = window.requestAnimationFrame(scannerQRCode);

    } catch (erreur) {
        // Réinitialise la caméra si son activation échoue.
        arreterCamera();
        cameraMessage.textContent = "Impossible d'ouvrir la caméra.";

    } finally {
        cameraBouton.disabled = false;
    }
});


// Arrête automatiquement la caméra lorsque l'utilisateur quitte la page.
window.addEventListener("pagehide", arreterCamera);


// Capture une image depuis le flux vidéo pour permettre son analyse.
function capturerImage() {

    // Vérifie que la caméra et les dimensions de la vidéo sont disponibles.
    if (!fluxCamera || video.readyState < HTMLMediaElement.HAVE_CURRENT_DATA || !video.videoWidth || !video.videoHeight || !contexte) {
        return null;
    }

    // Dessine l'image actuelle de la vidéo sur le canvas.
    canvas.width = video.videoWidth;
    canvas.height = video.videoHeight;
    contexte.drawImage(video, 0, 0, canvas.width, canvas.height);

    // Récupère les pixels de l'image au format attendu par jsQR.
    return contexte.getImageData(0, 0, canvas.width, canvas.height);
}


// Analyse régulièrement les images capturées afin de détecter un QR code.
function scannerQRCode(temps) {
    animationScan = null;

    // Arrête l'analyse si la caméra est inactive ou si un traitement est en cours.
    if (!scanEnCours || !fluxCamera || traitementEnCours) {
        return;
    }

    // Programme la prochaine analyse de l'image.
    animationScan = window.requestAnimationFrame(scannerQRCode);

    // Limite la fréquence des captures pour éviter de surcharger le navigateur.
    if (temps - derniereCapture < INTERVALLE_SCAN) {
        return;
    }
    derniereCapture = temps;

    // Vérifie que la bibliothèque jsQR est bien chargée.
    if (typeof window.jsQR !== "function") {
        cameraMessage.textContent = "Le lecteur QR n'est pas chargé.";
        return;
    }

    try {
        const image = capturerImage();

        if (!image) {
            return;
        }

        // Analyse les pixels de l'image pour rechercher un QR code.
        const code = window.jsQR(image.data, image.width, image.height, {
            inversionAttempts: "attemptBoth"
        });

        // Réinitialise le dernier QR détecté s'il n'est plus visible.
        if (!code || typeof code.data !== "string" || !code.data.trim()) {
            if (dernierQrDetecte && temps - dernierQrVu >= DELAI_REARMEMENT_QR) {
                dernierQrDetecte = null;
            }
            return;
        }

        // Récupère le contenu texte du QR code.
        const token = code.data.trim();
        dernierQrVu = temps;

        // Évite de traiter plusieurs fois le même QR code.
        if (token === dernierQrDetecte) {
            return;
        }

        dernierQrDetecte = token;

        // Transmet le token à la fonction chargée de son traitement.
        void traiterQRCode(token);

    } catch (erreur) {
        cameraMessage.textContent = "Impossible d'analyser l'image de la caméra.";
    }
}


// Traite le token récupéré après la détection d'un QR code.
async function traiterQRCode(token) {

    // Vérifie que la caméra est active et qu'aucun autre traitement n'est en cours.
    if (!fluxCamera || traitementEnCours) {
        return;
    }

    // Vérifie le format du token avant de l'envoyer au serveur.
    if (!/^[A-Za-z0-9_-]{43}$/.test(token)) {
        afficherResultat({ type: "invalide", message: "Ce QR code ne contient pas un token de copie valide." });
        reprendreScan();
        return;
    }

    // Suspend temporairement le scan pendant la vérification du token.
    traitementEnCours = true;
    scanEnCours = false;

    if (animationScan !== null) {
        window.cancelAnimationFrame(animationScan);
        animationScan = null;
    }

    cameraMessage.textContent = "Vérification de la copie auprès du serveur…";

    try {
        // Demande au serveur de vérifier la copie associée au token.
        const resultat = await verifierCopie(token);

        // Affiche le résultat reçu et actualise les compteurs.
        afficherResultat(resultat);
        mettreAJourCompteurs(resultat);

    } finally {
        // Termine le traitement et reprend le scan si la caméra est toujours active.
        traitementEnCours = false;
        reprendreScan();
    }
}


// Envoie le token au serveur Java pour vérifier la remise de la copie.
async function verifierCopie(token) {

    // Vérifie si l'adresse de la Servlet a déjà été configurée.
    if (!URL_VERIFICATION_COPIE) {
        return {
            type: "indisponible",
            token,
            message: "La vérification de remise n'est pas encore raccordée au serveur."
        };
    }

    try {
        // Envoie le token au serveur dans une requête POST au format JSON.
        const reponse = await fetch(URL_VERIFICATION_COPIE, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json"
            },
            body: JSON.stringify({ token })
        });

        // Récupère les données JSON renvoyées par la Servlet.
        let donnees;

        try {
            donnees = await reponse.json();
        } catch {
            return { type: "inconnu", token, message: "Le serveur a renvoyé une réponse illisible." };
        }

        // Interprète la réponse du serveur pour déterminer si la copie est acceptée.
        if (reponse.ok && donnees && donnees.acceptee === true) {
            return { type: "acceptee", token, message: donnees.message, heureRemise: donnees.heureRemise };
        }

        // Traite les refus explicitement communiqués par le serveur.
        if ((reponse.ok || (reponse.status >= 400 && reponse.status < 500))
                && donnees && donnees.acceptee === false) {
            return { type: "refusee", token, message: donnees.message };
        }

        // Gère les réponses qui ne permettent pas de confirmer le résultat.
        return {
            type: "erreur",
            token,
            message: reponse.ok
                ? "La réponse du serveur ne permet pas de confirmer la remise."
                : "Le serveur n'a pas pu vérifier cette copie."
        };

    } catch (erreur) {
        // Gère les problèmes de connexion avec le serveur.
        return { type: "erreur", token, message: "Serveur indisponible. Vérifiez la connexion et réessayez." };
    }
}


// Affiche le résultat de la vérification dans les éléments HTML.
function afficherResultat(resultat) {
    const message = typeof resultat.message === "string" && resultat.message.trim()
        ? resultat.message.trim()
        : "Résultat de vérification reçu.";

    // Cas où la copie est acceptée.
    if (resultat.type === "acceptee") {
        remiseStatut.textContent = "Acceptée";
        presenceStatut.textContent = typeof resultat.presenceEffectuee === "boolean"
            ? (resultat.presenceEffectuee ? "Effectuée" : "Non effectuée")
            : "Vérifiée par le serveur";
        remiseHeure.textContent = typeof resultat.heureRemise === "string" ? resultat.heureRemise : "Non communiquée";
        resultatMessage.textContent = message;
    }

    // Cas où la remise de la copie est refusée.
    else if (resultat.type === "refusee") {
        remiseStatut.textContent = "Refusée";
        remiseHeure.textContent = "—";
        resultatMessage.textContent = message;
    }

    // Cas où le QR code ne respecte pas le format attendu.
    else if (resultat.type === "invalide") {
        remiseStatut.textContent = "QR invalide";
        remiseHeure.textContent = "—";
        resultatMessage.textContent = message;
    }

    // Cas des erreurs ou des résultats qui ne peuvent pas être vérifiés.
    else {
        remiseStatut.textContent = "Non vérifiée";
        remiseHeure.textContent = "—";
        resultatMessage.textContent = message;
    }
}


// Actualise les compteurs en fonction du résultat de la vérification.
function mettreAJourCompteurs(resultat) {

    // Ignore les résultats sans token ou déjà comptabilisés.
    if (!resultat.token || tokensComptes.has(resultat.token)) {
        return;
    }

    // Incrémente le compteur si la copie est acceptée.
    if (resultat.type === "acceptee") {
        copiesAcceptees.textContent = String(Number(copiesAcceptees.textContent) + 1);
        tokensComptes.add(resultat.token);
    }

    // Incrémente le compteur si la copie est refusée.
    else if (resultat.type === "refusee") {
        copiesRefusees.textContent = String(Number(copiesRefusees.textContent) + 1);
        tokensComptes.add(resultat.token);
    }
}


// Relance le scanner après le traitement si la caméra est toujours active.
function reprendreScan() {
    if (fluxCamera) {
        scanEnCours = true;

        // Évite de créer plusieurs boucles de scan simultanément.
        if (animationScan === null) {
            animationScan = window.requestAnimationFrame(scannerQRCode);
        }
    }
}