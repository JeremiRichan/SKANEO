<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%!
    private String versionner(jakarta.servlet.ServletContext contexte, String chemin) throws java.io.IOException {
        java.net.URL fichier = contexte.getResource(chemin);
        return fichier == null ? chemin : chemin + "?v=" + fichier.openConnection().getLastModified();
    }
%>
<%
    response.setHeader("Cache-Control", "no-store");
    String base = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SKANEO - Présence des élèves</title>
    <link rel="stylesheet" href="<%= base + versionner(application, "/assets/css/presence.css") %>">
    <script src="<%= base + versionner(application, "/assets/vendor/jsQR.js") %>" defer></script>
    <script type="module" src="<%= base + versionner(application, "/assets/js/presence.js") %>"></script>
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
        <h1>Scan des badges</h1>
        <p class="introduction">Scannez le badge pour préparer la feuille d’examen, ou le QR d’une copie pour la vérifier.</p>

        <div class="contenu">
            <section class="camera" aria-labelledby="camera-titre">
                <h2 id="camera-titre">Caméra</h2>
                <div class="apercu">
                    <video id="camera-video" autoplay muted playsinline aria-label="Aperçu de la caméra" hidden></video>
                    <canvas id="cadre-qr" class="cadre-qr" aria-hidden="true" hidden></canvas>
                    <p id="camera-attente">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" focusable="false">
                            <path d="m14.5 4 1.5 3h4a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V9a2 2 0 0 1 2-2h4l1.5-3Z" />
                            <circle cx="12" cy="13" r="4" />
                        </svg>
                        <span>Caméra désactivée</span>
                    </p>
                </div>
                <button id="camera-bouton" class="bouton-principal" type="button" aria-pressed="false"
                        data-extracteur="<%= base + versionner(application, "/assets/js/extraction-badge.js") %>">Activer la caméra</button>
                <p id="camera-message" class="message" role="status">Activez la caméra pour afficher l’aperçu.</p>
                <label class="option-copie"><input type="checkbox" id="traiter-copie" checked>
                    Préparer ou vérifier la copie après le scan
                </label>
                <form id="scan-copie" method="post" action="<%= base %>/examqr/" hidden autocomplete="off">
                    <input type="hidden" name="csrf" value="${csrf}">
                    <input type="hidden" name="action" value="scanner">
                    <input id="code-copie" type="hidden" name="code">
                    <input type="hidden" name="nom">
                    <input type="hidden" name="prenom">
                    <input type="hidden" name="nomComplet">
                    <input type="hidden" name="niveau">
                </form>
            </section>

            <section class="informations" aria-labelledby="presence-titre">
                <h2 id="presence-titre">Dernier badge lu</h2>
                <div aria-live="polite" aria-atomic="true">
                    <dl id="fiche-badge" hidden>
                        <div>
                            <dt id="libelle-nom">Nom</dt>
                            <dd id="eleve-nom">—</dd>
                        </div>
                        <div id="champ-prenom">
                            <dt>Prénom</dt>
                            <dd id="eleve-prenom">—</dd>
                        </div>
                        <div>
                            <dt>N° d’inscription</dt>
                            <dd id="eleve-numero">—</dd>
                        </div>
                        <div>
                            <dt>Niveau</dt>
                            <dd id="eleve-niveau">—</dd>
                        </div>
                    </dl>
                    <p id="presence-statut">En attente d’un badge</p>
                </div>
                <details id="lecture-qr" hidden>
                    <summary>Contenu du dernier QR lu</summary>
                    <pre id="contenu-qr"></pre>
                </details>
                <details class="saisie-badge">
                    <summary>Badge oublié ? Préparer la feuille manuellement</summary>
                    <p>Saisissez le matricule de l’étudiant. Le système vérifie l’inscription dans la base.</p>
                    <form method="post" action="<%= base %>/examqr/" autocomplete="off">
                        <input type="hidden" name="csrf" value="${csrf}">
                        <input type="hidden" name="action" value="scanner-badge">
                        <label for="matricule-manuel">N° d’inscription</label>
                        <input id="matricule-manuel" name="badge" maxlength="20"
                               pattern="[A-Za-z0-9][A-Za-z0-9/_\-]{0,19}"
                               title="1 à 20 caractères : lettres, chiffres, /, _ ou -. Commencez par une lettre ou un chiffre."
                               placeholder="Ex. UA008021FS2026L1" required>
                        <button type="submit">Préparer la feuille</button>
                    </form>
                </details>

                <details class="saisie-badge">
                    <summary>Retrouver une copie existante</summary>
                    <p>Pour une feuille perdue, saisissez le matricule et le numéro de l’épreuve.</p>
                    <form method="post" action="<%= base %>/examqr/" autocomplete="off">
                        <input type="hidden" name="csrf" value="${csrf}">
                        <input type="hidden" name="action" value="rechercher">
                        <label for="matricule-recherche">N° d’inscription</label>
                        <input id="matricule-recherche" name="badge" maxlength="20"
                               pattern="[A-Za-z0-9][A-Za-z0-9/_\-]{0,19}"
                               placeholder="Ex. UA008021FS2026L1" required>
                        <label for="examen-recherche">N° de l’épreuve (id)</label>
                        <input id="examen-recherche" name="examenId" type="number" min="1" required>
                        <button type="submit">Retrouver la copie</button>
                    </form>
                </details>

            </section>
        </div>
    </main>
</body>
</html>
