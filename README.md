# SKANEO

Interface JSP de scan des badges et de suivi des présences, sans framework.

## Lancer dans Eclipse

Le projet est configuré comme **Dynamic Web Project**, avec **Java 17** et
**Tomcat 10.1**. Le dossier web est `src/main/webapp` et l’adresse de l’application
est `http://localhost:8081/SKANEO/` sur le serveur Eclipse local.

1. Dans Eclipse IDE for Enterprise Java and Web Developers, importer le dossier
   du dépôt avec **File > Import > General > Existing Projects into Workspace**.
   Laisser **Copy projects into workspace** décoché pour travailler dans ce dépôt.
   Si le projet est déjà ouvert, faire **Refresh (F5)**, puis le fermer et le rouvrir
   avec **Close Project / Open Project** pour recharger sa configuration.
2. Dans **Properties > Targeted Runtimes**, sélectionner **Apache Tomcat v10.1**.
   Ce runtime existe déjà dans le workspace local. Sur un autre poste, le créer
   dans **Window > Preferences > Server > Runtime Environments > Add** en indiquant
   le dossier d’installation de Tomcat 10.1 et un JDK 17.
3. Dans la vue **Servers**, double-cliquer sur **Tomcat v10.1 Server at localhost**.
   Dans **Ports**, utiliser **8081** pour **HTTP/1.1** et **8006** pour
   **Tomcat admin port**, puis enregistrer. Le port 8080 est déjà utilisé sur ce
   poste par un autre serveur ; ce serveur ne contient pas SKANEO et renvoie 404.
4. Faire **Project > Clean**, puis clic droit sur le projet **SKANEO > Run As >
   Run on Server** et sélectionner **Tomcat v10.1 Server at localhost**.
5. Ouvrir `http://localhost:8081/SKANEO/` dans un navigateur pour utiliser la caméra.
   La page à lancer est `index.jsp` ; la vue dans `WEB-INF` s’ouvre par cette page.

L’interface lit les badges localement, sans connexion à une base de données.
Lire un badge ne vérifie pas l’identité de l’étudiant et ne marque pas sa présence.

Si Tomcat échoue avec une erreur qui mentionne une autre application, vérifier
la liste des modules dans la vue **Servers > Tomcat > Add and Remove**. Le serveur
local ne déploie plus `e-resaka` : cette application empêchait le démarrage avec
`ClassNotFoundException: com.google.gson.Gson`. Son projet reste conservé.

Les dossiers Java existants sont conservés. Le dossier source Java d’Eclipse
reste `data`, avec les classes compilées dans `bin`. Les autres dossiers métier
ne sont pas encore intégrés au chemin de compilation du projet.

## Vérifier le scan QR

1. Après une modification du front, sélectionner **SKANEO** dans Eclipse et appuyer sur
   **F5**. Dans **Servers**, faire un clic droit sur Tomcat > **Publish**, puis recharger
   `http://localhost:8081/SKANEO/` avec **Ctrl+F5**.
2. Cliquer sur **Activer la caméra**, autoriser l’accès et présenter le
   [badge de démonstration](docs/badge-exemple.svg), imprimé ou affiché sur un autre écran.
   Le contour rouge doit suivre les quatre coins. À droite de la caméra, même sur téléphone, la fiche
   **Dernier badge lu** doit afficher **Exemple**, **Aina**,
   **UA008021FS2026L1** et **L1**. Le résumé sous la caméra et la fiche sont mis à jour dès la lecture,
   sans recharger la page. Retirer le badge : seul le contour disparaît. Le badge suivant remplace les données.
3. Présenter le [QR de texte libre](docs/qr-test.svg) : il est aussi entouré, mais les champs étudiant
   sont effacés et **Contenu du dernier QR lu** s’ouvre automatiquement sur `SKANEO-TEST`.
   **Arrêter la caméra** efface également le contenu lu.

Si le bouton ne répond pas ou qu’aucun QR n’est entouré, vérifier que les deux fichiers
`/SKANEO/assets/vendor/jsQR.js` et `/SKANEO/assets/js/extraction-badge.js` sont accessibles
sur le port **8081**. Une réponse **404** indique une publication incomplète. Si **Publish**
n’a pas suffi, faire un clic droit sur Tomcat > **Clean…**, laisser Eclipse republier, puis recharger la page.

## Extraire les données d’un badge

Le module `src/main/webapp/assets/js/extraction-badge.js` accepte trois formats :

- Le format du badge universitaire : `Nom complet|numéro d’inscription`, par exemple
  `Léa Marie DU BOURG|UA000042FS2026L2` (fictif). Le nom complet est affiché tel quel, sans séparer
  le nom de famille des prénoms. Pour les numéros de type `UA…FS` suivis de l’année sur quatre chiffres
  et de `L1`, `L2` ou `L3`, le lecteur affiche ce suffixe comme niveau ; sinon il laisse le niveau vide.
- Un numéro d’inscription seul, par exemple `UA008021FS2026L1`. Pour le distinguer d’un mot,
  le lecteur exige au moins un chiffre. Les zéros initiaux sont conservés.
- Un objet JSON comme [cet exemple fictif](docs/badge-exemple.json). `num_inscription`
  (ou `numInscription`) est obligatoire ; `nom`, `prenom` et `niveau` sont des textes facultatifs.

Dans les trois formats, le numéro compte 1 à 20 caractères : lettres ASCII, chiffres, `/`, `_` ou `-`,
avec une lettre ou un chiffre en première position. Un autre contenu reste consultable en texte brut,
sans ouvrir de lien. Rien n’est transmis ni conservé après l’arrêt de la caméra.
La prochaine étape côté serveur est de rechercher l’étudiant par son numéro avant tout pointage.

Tests de l’extraction et de l’affichage (Node.js 24, sans dépendance à installer) : `node --test test/*.test.mjs`.
