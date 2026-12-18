# SKANEO

Application JSP de lecture des badges étudiants et de génération des feuilles d’examen.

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
4. Configurer la connexion MySQL comme indiqué dans la section **Configurer ExamQR** ci-dessous.
   Faire **Project > Clean**, puis clic droit sur le projet **SKANEO > Run As >
   Run on Server** et sélectionner **Tomcat v10.1 Server at localhost**.
5. Ouvrir `http://localhost:8081/SKANEO/` dans un navigateur pour utiliser la caméra.
   La page à lancer est `index.jsp` ; la vue dans `WEB-INF` s’ouvre par cette page.

Par défaut, un badge reconnu déclenche la préparation de la feuille. MySQL fournit
l’identité et l’épreuve à partir du matricule extrait. Pour lire les badges localement,
décocher **Préparer ou vérifier la copie après le scan**. Le pointage des présences reste une opération distincte.

Si Tomcat échoue avec une erreur qui mentionne une autre application, vérifier
la liste des modules dans la vue **Servers > Tomcat > Add and Remove**. Le serveur
local ne déploie plus `e-resaka` : cette application empêchait le démarrage avec
`ClassNotFoundException: com.google.gson.Gson`. Son projet reste conservé.

Eclipse compile `data` et `src/main/java` vers `bin`. Le conteneur **Web App Libraries**
ajoute les JAR de `src/main/webapp/WEB-INF/lib` au Build Path. Tomcat fournit l’API Servlet.
Les tests Java de `src/test/java` sont compilés à part dans `bin-test`.

## Vérifier le scan QR

1. Après une modification du front, sélectionner **SKANEO** dans Eclipse et appuyer sur
   **F5**. Dans **Servers**, faire un clic droit sur Tomcat > **Publish**, puis recharger
   `http://localhost:8081/SKANEO/` avec **Ctrl+F5**.
2. Pour vérifier la lecture locale, décocher **Préparer ou vérifier la copie après le scan**.
   Cliquer sur **Activer la caméra**, autoriser l’accès et présenter le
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
sans ouvrir de lien. En mode ExamQR, le navigateur transmet le matricule extrait ou le token d’une feuille
par POST. Les images de la caméra restent dans le navigateur. La lecture locale efface la fiche à l’arrêt de la caméra.

Les tests de l’extraction et de l’affichage s’exécutent avec Node.js 22.23 ou 24 via `node --test test/*.test.mjs`.

## Configurer ExamQR

1. Sur MySQL 8.4, utiliser le script universitaire pour une installation neuve. Sur une base universitaire
   existante contenant `etudiants` et `matieres`, appliquer uniquement `examqr.sql` dans cette base.
   Les clés texte doivent avoir la même collation que les colonnes référencées.
   Le script PostgreSQL historique se trouve à la racine. Les commandes MySQL se lancent depuis le dépôt.

   ```sh
   mysql -u administrateur -p < sql/mysql/universitaire_db.sql
   mysql -u administrateur -p universitaire_db < sql/mysql/examqr.sql
   ```

2. Pour essayer le badge fourni dans une base de démonstration, charger l’inscription fictive d’Aina Exemple
   à **Algorithmique**. La date de l’épreuve suit `CURRENT_DATE` de MySQL au moment de l’exécution.

   ```sh
   mysql -u administrateur -p universitaire_db < sql/mysql/demo-badge.sql
   ```

3. Configurer un compte JDBC avec `SELECT` sur `etudiants`, `matieres`, `examens`, `creneaux_examens`,
   `inscriptions_examens` et `copie_examen`, et `INSERT, UPDATE` sur `copie_examen`.
   Placer sa configuration dans un fichier privé situé hors du dossier web.

   ```xml
   <database>
     <driver>com.mysql.cj.jdbc.Driver</driver>
     <url>jdbc:mysql://localhost:3306/universitaire_db?sslMode=REQUIRED</url>
     <username>examqr_app</username>
     <password>MOT_DE_PASSE_DU_COMPTE</password>
   </database>
   ```

   Dans **Servers > Tomcat > Open launch configuration > Arguments > VM arguments**,
   ajouter `-Dskaneo.database.config=/chemin/absolu/database.xml`. Tomcat peut aussi lire
   `$CATALINA_BASE/conf/database.xml`. Les lancements Java historiques acceptent toujours
   `database.xml` dans le répertoire de travail.

4. Dans Eclipse, vérifier les cinq JAR sous **Java Build Path > Libraries > Web App Libraries**.
   Le projet fournit ZXing Core et Java SE 3.5.4, MySQL Connector/J 9.7.0 et Jakarta Tags
   (API 3.0.2 et implémentation 3.0.1). Sélectionner **Run on Server**, puis ouvrir
   [le scanner ExamQR](http://localhost:8081/SKANEO/examqr/) dans Firefox. Utiliser HTTPS
   pour accéder au scanner depuis un autre poste.

5. Charger les données de démonstration (emploi du temps réel + examens du jour). La base de
   données n'est **pas versionnée** dans Git : chaque poste crée et remplit la sienne localement.
   Les scripts ci-dessous chargent les CSV du dépôt (étudiants, matières, classifications,
   emploi du temps `edt.csv`) et des présences de démonstration, puis inscrivent **tous** les
   étudiants aux épreuves du jour pour que le scan d'un badge fonctionne avec n'importe quel
   étudiant de la base.

   ```sh
   mysql -u administrateur -p --default-character-set=utf8mb4 universitaire_db < sql/mysql/demo-emploi-du-temps.sql
   mysql -u administrateur -p --default-character-set=utf8mb4 universitaire_db < sql/mysql/demo-inscriptions-examens-tous.sql
   ```

   Ordre important : lancer `demo-emploi-du-temps.sql` d'abord, puis
   `demo-inscriptions-examens-tous.sql` (le script d'emploi du temps réinitialise les tables
   d'examen). Les inscriptions d'examen sont datées du jour (`CURRENT_DATE`) ; relancer
   `demo-inscriptions-examens-tous.sql` si vous testez un autre jour. Ces données sont de
   démonstration (aucun `notes.csv` n'est fourni). Test affichage temps réel après import :
   `http://localhost:8081/SKANEO/affichage-temps-reel?horaire=14/12%2007h-09h`.

## Préparer et vérifier une feuille

Pour préparer une session réelle, le gestionnaire crée l’épreuve pour une matière existante
et y inscrit les étudiants concernés. Exemple pour un étudiant et une matière déjà présents,
en remplaçant les valeurs par celles de la scolarité.

```sql
START TRANSACTION;
INSERT INTO examens (code_matiere, date_examen, session_examen)
VALUES ('ALGO-L1', CURRENT_DATE, 'Session normale');
INSERT INTO inscriptions_examens (examen_id, num_inscription)
VALUES (LAST_INSERT_ID(), 'UA008021FS2026L1');
COMMIT;
```

Activer la caméra et présenter un badge. On peut également ouvrir **Saisir un matricule sans caméra**.
Une seule inscription ouverte prépare automatiquement la feuille. Plusieurs épreuves ouvertes donnent un choix
parmi les inscriptions de cet étudiant. Un créneau facultatif dans `creneaux_examens` délimite la distribution
en heure locale de MySQL, début inclus et fin exclue. Sans créneau, l’épreuve est ouverte toute sa journée.

La feuille A4 porte la matière, la date, la session et un QR de 35 mm. Sous le QR, une barre
numérotée de 1 à 20 permet de cocher la note sur papier ou de la sélectionner dans l’aperçu avant impression. Le nom et le matricule
sont visibles sur la fiche opérateur. Après la sortie papier, utiliser **Confirmer l’impression**.
Un second scan du badge retrouve la même copie. Une réimpression explicitement confirmée remplace
le token et invalide l’ancien QR. Scanner le QR de la feuille pour vérifier son attribution et son statut.
Pour une feuille perdue après la fermeture du créneau, ouvrir **Retrouver une copie existante**
et saisir le matricule et le numéro de l’épreuve. Le statut de la copie détermine si elle peut être réimprimée.

Dans Eclipse, exécuter `com.test.TestExamQR` comme **Java Application** pour tester le token,
le hash et le PNG. Pour les tests JDBC, préparer une base de test distincte à l’aide des deux scripts
de schéma, ajouter `--mysql` dans **Program arguments** et indiquer son XML JDBC dans **VM arguments**.
Le compte de test doit pouvoir lire et modifier les jeux d’essai, y compris les supprimer.

[Documentation pédagogique du module ExamQR (PDF)](Documentation_Module_Generation_QR_ExamQR.pdf)
