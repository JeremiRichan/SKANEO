const themeBouton = document.getElementById("theme-bouton");
const cameraBouton = document.getElementById("camera-bouton");
const video = document.getElementById("camera-video");
const cameraAttente = document.getElementById("camera-attente");
const cameraMessage = document.getElementById("camera-message");
let fluxCamera = null;

// Bascule le thème et met aussi à jour les attributs d'accessibilité.
themeBouton.addEventListener("click", function () {
    const modeNuit = document.body.classList.toggle("mode-nuit");
    themeBouton.setAttribute("aria-label",
        modeNuit ? "Activer le mode jour" : "Activer le mode nuit");
    themeBouton.setAttribute("aria-pressed", String(modeNuit));
});

// Arrête toutes les pistes du flux caméra et remet l'interface à zéro.
function arreterCamera() {
    if (fluxCamera) {
        fluxCamera.getTracks().forEach(function (piste) {
            piste.stop();
        });
        fluxCamera = null;
    }
    video.srcObject = null;
    video.hidden = true;
    cameraAttente.hidden = false;
    cameraBouton.textContent = "Activer la caméra";
    cameraBouton.setAttribute("aria-pressed", "false");
    cameraMessage.textContent = "Activer la caméra pour scanner une copie";
}

cameraBouton.addEventListener("click", async function () {
    if (fluxCamera) {
        arreterCamera();
        return;
    }

    if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
        cameraMessage.textContent = "Caméra indisponible sur ce navigateur.";
        return;
    }

    cameraBouton.disabled = true;
    cameraMessage.textContent = "Autorisation de la caméra en cours...";

    try {
        // getUserMedia utilise la caméra arrière lorsque celle-ci est disponible.
        fluxCamera = await navigator.mediaDevices.getUserMedia({
            video: { facingMode: "environment" },
            audio: false
        });
        video.srcObject = fluxCamera;
        video.hidden = false;
        cameraAttente.hidden = true;
        await video.play();
        cameraBouton.textContent = "Arrêter la caméra";
        cameraBouton.setAttribute("aria-pressed", "true");
        cameraMessage.textContent = "Caméra active. Scannez le QR code de la copie.";
    } catch (erreur) {
        arreterCamera();
        cameraMessage.textContent = "Impossible d'ouvrir la caméra.";
    } finally {
        cameraBouton.disabled = false;
    }
});

// Arrête automatiquement la caméra lorsque la page est quittée ou mise en arrière-plan.
window.addEventListener("pagehide", arreterCamera);

