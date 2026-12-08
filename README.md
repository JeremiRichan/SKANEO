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

L’interface fonctionne sans connexion à une base de données. Les informations
de présence seront reliées au traitement des badges dans une prochaine étape.

Si Tomcat échoue avec une erreur qui mentionne une autre application, vérifier
la liste des modules dans la vue **Servers > Tomcat > Add and Remove**. Le serveur
local ne déploie plus `e-resaka` : cette application empêchait le démarrage avec
`ClassNotFoundException: com.google.gson.Gson`. Son projet reste conservé.

Les dossiers Java existants sont conservés. Le dossier source Java d’Eclipse
reste `data`, avec les classes compilées dans `bin`. Les autres dossiers métier
ne sont pas encore intégrés au chemin de compilation du projet.
