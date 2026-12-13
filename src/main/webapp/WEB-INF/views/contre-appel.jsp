<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SKANEO - Contre-appel des élèves</title>
    
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/contre-appel.css">
    <script src="<%= request.getContextPath() %>/assets/vendor/jsQR.js" defer></script>
    <script src="<%= request.getContextPath() %>/assets/js/contre-appel.js" defer></script> 
</head>
<body>
    <header>
        <a class="logo" href="<%= request.getContextPath() %>/">SKANEO</a>
        <button id="theme-bouton" type="button" aria-label="Activer le mode nuit" title="Activer le mode nuit" aria-pressed="false">
            <svg class="icone-lune" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" focusable="false">
                <path d="M20.9 13.1A9 9 0 0 1 10.9 3.1a9 9 0 1 0 10 10Z" />
            </svg>
            <svg class="icone-soleil" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" aria-hidden="true" focusable="false">
                <circle cx="12" cy="12" r="4" />
                <path d="M12 2v2m0 16v2M2 12h2m16 0h2M4.9 4.9l1.4 1.4m11.4 11.4 1.4 1.4m0-14.2-1.4 1.4M6.3 17.7l-1.4 1.4" />
            </svg>
        </button>
    </header>
    
    <main>
        <h1>Contre-appel des élèves</h1>

        <p class="description">Vérification et confirmation de la remise des copies après l'examen</p> 

        <div class="contenu">
            <!-- Zone du scan du QR code de la copie -->

            <section class="camera" aria-labelledby="camera-titre">
                <h2 id="camera-titre">Scanner les copies</h2>

                <div class="apercu">
                    <video id="camera-video" autoplay muted playsinline aria-label="Aperçu de la caméra" hidden></video>
                    <p id="camera-attente">
                        <span>Caméra désactivée</span>
                    </p>
                </div>

                    <button id="camera-bouton" class="bouton-principal" type="button" aria-pressed="false">Activer la caméra</button>
                    <p id="camera-message" class="message" role="status">
                        Activer la caméra pour scanner une copie
                    </p>
            </section>

            <!--  Résultats du contre appel -->
            <section class="informations" aria-labelledby="resultat-titre">
                <h2 id="resultat-titre">Résultat Contre Appel</h2>
                <dl>
                    <div>
                        <dt>Première présence</dt>
                        <dd id="presence-statut">En attente</dd>
                    </div>

                    <div>
                        <dt>Remise de copie</dt>
                        <dd id="remise-statut">En attente</dd>
                    </div>

                    <div>
                        <dt>Heure de remise</dt>
                        <dd id="remise-heure">-</dd>
                    </div>

                </dl>

                <p id="resultat-message" class="message" role="status" aria-live="polite">
                    Aucune copie scannée pour le moment.
                </p>
            </section>

        </div>

        <!-- Statistiques -->
         <section class="statistiques" aria-labelledby="statistiques-titre">

            <h2 id="statistiques-titre">Suivi des remises</h2>

            <div class="compteurs">

                <div class="compteur">
                    <span id="copies-acceptees">0</span>
                    <p>Copies acceptées</p>
                </div>

                <div class="compteur">
                    <span id="copies-refusees">0</span>
                    <p>Copies refusées</p>
                </div>

            </div>

        </section>

    </main>


</body>
</html>

