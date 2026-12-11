const themeBouton = document.getElementById("theme-bouton");
const cameraBouton = document.getElementById("camera-bouton");
const video = document.getElementById("camera-video");
const cadreQr = document.getElementById("cadre-qr");
const cameraAttente = document.getElementById("camera-attente");
const cameraMessage = document.getElementById("camera-message");
const ficheBadge = document.getElementById("fiche-badge");
const libelleNom = document.getElementById("libelle-nom");
const eleveNom = document.getElementById("eleve-nom");
const champPrenom = document.getElementById("champ-prenom");
const elevePrenom = document.getElementById("eleve-prenom");
const eleveNumero = document.getElementById("eleve-numero");
const eleveNiveau = document.getElementById("eleve-niveau");
const presenceStatut = document.getElementById("presence-statut");
const lectureQr = document.getElementById("lecture-qr");
const contenuQr = document.getElementById("contenu-qr");
const traiterCopie = document.getElementById("traiter-copie");
const scanCopie = document.getElementById("scan-copie");
const codeCopie = document.getElementById("code-copie");
const imageAnalyse = document.createElement("canvas");
const contexteAnalyse = imageAnalyse.getContext("2d", { willReadFrequently: true });
const contexteCadre = cadreQr.getContext("2d");
const dimensionRapide = 1280;
const dimensionDetail = 1920;
const intervalleAnalyse = 150;
const delaiPerteQr = 400;
const invitationScan = "Caméra active. Présentez un code QR devant l’objectif.";
let extraireBadge = null;
let fluxCamera = null;
let animationAnalyse = null;
let derniereAnalyse = 0;
let derniereDetection = 0;
let analyseDetaillee = false;
let dernierContenu = null;
let envoiEnCours = false;

themeBouton.addEventListener("click", function () {
    const modeNuit = document.body.classList.toggle("mode-nuit");
    const libelle = modeNuit ? "Activer le mode jour" : "Activer le mode nuit";
    themeBouton.setAttribute("aria-label", libelle);
    themeBouton.title = libelle;
    themeBouton.setAttribute("aria-pressed", String(modeNuit));
});

function adapterDimensionsAnalyse() {
    const dimensionVideo = Math.max(video.videoWidth, video.videoHeight);
    const echelleRapide = dimensionVideo > dimensionRapide ? dimensionRapide / dimensionVideo : 0.75;
    const echelle = analyseDetaillee ? Math.min(1, dimensionDetail / dimensionVideo) : echelleRapide;
    const largeur = Math.round(video.videoWidth * echelle);
    const hauteur = Math.round(video.videoHeight * echelle);

    if (imageAnalyse.width !== largeur || imageAnalyse.height !== hauteur) {
        imageAnalyse.width = largeur;
        imageAnalyse.height = hauteur;
    }
    if (cadreQr.width !== video.videoWidth || cadreQr.height !== video.videoHeight) {
        cadreQr.width = video.videoWidth;
        cadreQr.height = video.videoHeight;
    }
}

function dessinerCadreQr(coins) {
    contexteCadre.setTransform(cadreQr.width / imageAnalyse.width, 0, 0, cadreQr.height / imageAnalyse.height, 0, 0);
    contexteCadre.clearRect(0, 0, imageAnalyse.width, imageAnalyse.height);
    contexteCadre.beginPath();
    contexteCadre.moveTo(coins.topLeftCorner.x, coins.topLeftCorner.y);
    contexteCadre.lineTo(coins.topRightCorner.x, coins.topRightCorner.y);
    contexteCadre.lineTo(coins.bottomRightCorner.x, coins.bottomRightCorner.y);
    contexteCadre.lineTo(coins.bottomLeftCorner.x, coins.bottomLeftCorner.y);
    contexteCadre.closePath();
    contexteCadre.strokeStyle = "#ff2338";
    contexteCadre.lineWidth = Math.max(2, Math.max(imageAnalyse.width, imageAnalyse.height) / 240);
    contexteCadre.lineJoin = "round";
    contexteCadre.stroke();
    cadreQr.hidden = false;
}

function afficherLecture(contenu) {
    if (contenu === dernierContenu) {
        return;
    }
    const badge = extraireBadge?.(contenu);
    // Pour 32 octets en Base64url, les deux derniers bits d’encodage sont nuls.
    const tokenCopie = typeof contenu === "string" && /^[A-Za-z0-9_-]{42}[AEIMQUYcgkosw048]$/.test(contenu);
    const texteLisible = Boolean(contenu?.trim()) && !tokenCopie;
    libelleNom.textContent = badge?.nomComplet ? "Nom complet" : "Nom";
    eleveNom.textContent = badge?.nomComplet || badge?.nom || "—";
    champPrenom.hidden = Boolean(badge?.nomComplet);
    elevePrenom.textContent = badge?.prenom || "—";
    eleveNumero.textContent = badge?.numInscription || "—";
    eleveNiveau.textContent = badge?.niveau || "—";
    ficheBadge.hidden = !badge;
    contenuQr.textContent = texteLisible ? contenu : "";
    lectureQr.hidden = !texteLisible;
    lectureQr.open = texteLisible && !badge;
    if (contenu === null) {
        presenceStatut.textContent = "En attente d’un badge";
    } else if (badge) {
        const identite = badge.nomComplet || [badge.prenom, badge.nom].filter(Boolean).join(" ");
        cameraMessage.textContent = "Badge lu : " + [identite, badge.numInscription, badge.niveau].filter(Boolean).join(" · ");
        presenceStatut.textContent = "Badge lu · présence non enregistrée";
    } else if (tokenCopie) {
        presenceStatut.textContent = "QR de copie reconnu";
        cameraMessage.textContent = "QR de copie lu.";
    } else if (texteLisible) {
        presenceStatut.textContent = extraireBadge ? "Format de badge non reconnu" : "Module d’extraction indisponible";
        cameraMessage.textContent = "QR lu. Le texte décodé est affiché à droite.";
    } else {
        presenceStatut.textContent = "Aucune donnée texte dans ce QR";
        cameraMessage.textContent = "QR lu, mais sans texte exploitable.";
    }
    dernierContenu = contenu;
    if (traiterCopie.checked && !envoiEnCours && (badge || tokenCopie)) {
        envoiEnCours = true;
        codeCopie.value = badge ? badge.numInscription : contenu;
        for (const champ of ["nom", "prenom", "nomComplet", "niveau"]) {
            scanCopie.elements.namedItem(champ).value = badge?.[champ] || "";
        }
        cameraMessage.textContent = badge ? "Génération de la feuille…" : "Vérification de la copie…";
        scanCopie.requestSubmit();
    }
}

function chercherCodeQr(temps) {
    if (!fluxCamera || envoiEnCours) {
        animationAnalyse = null;
        return;
    }

    animationAnalyse = window.requestAnimationFrame(chercherCodeQr);

    if (video.readyState < HTMLMediaElement.HAVE_CURRENT_DATA
            || !video.videoWidth || !video.videoHeight
            || temps - derniereAnalyse < intervalleAnalyse) {
        return;
    }

    derniereAnalyse = temps;
    adapterDimensionsAnalyse();
    let codeQr;
    try {
        contexteAnalyse.drawImage(video, 0, 0, imageAnalyse.width, imageAnalyse.height);
        const pixels = contexteAnalyse.getImageData(0, 0, imageAnalyse.width, imageAnalyse.height);
        codeQr = window.jsQR(pixels.data, pixels.width, pixels.height, { inversionAttempts: "attemptBoth" });
    } catch (erreur) {
        if (erreur.name !== "InvalidStateError") {
            arreterCamera();
            cameraMessage.textContent = "Impossible d’analyser l’image de la caméra. Réactivez-la pour réessayer.";
        }
        return;
    }

    if (codeQr) {
        afficherLecture(codeQr.data ?? "");
        dessinerCadreQr(codeQr.location);
        derniereDetection = temps;
    } else {
        analyseDetaillee = !analyseDetaillee;
        if (!cadreQr.hidden && temps - derniereDetection >= delaiPerteQr) {
            cadreQr.hidden = true;
        }
    }
}

function arreterCamera() {
    if (animationAnalyse !== null) {
        window.cancelAnimationFrame(animationAnalyse);
        animationAnalyse = null;
    }

    if (fluxCamera) {
        fluxCamera.getTracks().forEach(function (piste) {
            piste.stop();
        });
        fluxCamera = null;
    }

    derniereAnalyse = 0;
    derniereDetection = 0;
    analyseDetaillee = false;
    envoiEnCours = false;
    codeCopie.value = "";
    cadreQr.hidden = true;
    cadreQr.width = 0;
    imageAnalyse.width = 0;
    afficherLecture(null);
    video.srcObject = null;
    video.hidden = true;
    cameraAttente.hidden = false;
    cameraBouton.textContent = "Activer la caméra";
    cameraBouton.setAttribute("aria-pressed", "false");
    cameraMessage.textContent = "Activez la caméra pour afficher l’aperçu.";
}

cameraBouton.addEventListener("click", async function () {
    if (fluxCamera) {
        arreterCamera();
        return;
    }

    if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
        cameraMessage.textContent = "La caméra nécessite un navigateur compatible et une adresse localhost ou HTTPS.";
        return;
    }

    if (typeof window.jsQR !== "function") {
        cameraMessage.textContent = "Lecteur QR non chargé. Vérifiez que jsQR.js est publié avec l’application, puis rechargez la page.";
        return;
    }

    if (!contexteAnalyse || !contexteCadre) {
        cameraMessage.textContent = "Ce navigateur ne permet pas d’analyser l’image de la caméra.";
        return;
    }

    cameraBouton.disabled = true;
    cameraMessage.textContent = "Autorisez l’accès à la caméra dans le navigateur.";

    try {
        if (!extraireBadge) {
            try {
                ({ extraireBadge } = await import(cameraBouton.dataset.extracteur || "./extraction-badge.js"));
            } catch {
                extraireBadge = null;
            }
        }
        fluxCamera = await navigator.mediaDevices.getUserMedia({
            video: {
                facingMode: { ideal: "environment" },
                width: { ideal: dimensionDetail },
                height: { ideal: 1080 },
                focusMode: { ideal: "continuous" }
            },
            audio: false
        });
        video.srcObject = fluxCamera;
        fluxCamera.getVideoTracks()[0].addEventListener("ended", arreterCamera, { once: true });
        video.hidden = false;
        cameraAttente.hidden = true;
        await video.play();
        cameraBouton.textContent = "Arrêter la caméra";
        cameraBouton.setAttribute("aria-pressed", "true");
        cameraMessage.textContent = invitationScan;
        animationAnalyse = window.requestAnimationFrame(chercherCodeQr);
    } catch (erreur) {
        arreterCamera();

        if (erreur.name === "NotAllowedError") {
            cameraMessage.textContent = "Accès refusé. Autorisez la caméra dans les paramètres du navigateur.";
        } else if (erreur.name === "NotFoundError") {
            cameraMessage.textContent = "Aucune caméra détectée sur cet appareil.";
        } else {
            cameraMessage.textContent = "Impossible d’ouvrir la caméra. Vérifiez qu’elle est disponible.";
        }
    } finally {
        cameraBouton.disabled = false;
    }
});

window.addEventListener("pagehide", arreterCamera);
