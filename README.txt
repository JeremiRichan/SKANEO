# Module d'impression PDF – JMail / Gestion des examens

## 1. Présentation

Ce module permet d'imprimer un document PDF généré par un autre module de l'application Java.

Il utilise :
- **Java** : développement du service d'impression.
- **CUPS** : gestion du système d'impression sous Linux.
- **lp** : commande Linux permettant d'envoyer un document à l'imprimante.

### Responsabilité du module

Le module reçoit uniquement le chemin d'un fichier PDF déjà généré.

Il prend en charge :
- La vérification de l'existence du fichier.
- L'envoi du PDF à CUPS.
- La récupération des messages de confirmation ou d'erreur.
- La vérification du code de retour de la commande.

Il ne prend pas en charge la génération du PDF, la gestion des étudiants, les badges ou les QR codes.

---

## 2. Environnement de développement

Configuration utilisée pendant le développement :

| Élément | Version / environnement |
|---|---|
| Système | Kali Linux Rolling |
| Java | Oracle JDK 26.0.1 |
| Compilateur | javac 26.0.1 |
| Maven | 3.9.16 |
| Système d'impression | CUPS |
| Commande d'impression | lp |

**Remarque :** Maven est installé sur l'environnement de développement, mais le module utilise uniquement les bibliothèques standard de Java. Il n'a donc pas besoin d'une dépendance Maven supplémentaire.

---

## 3. Installation des outils sous Kali Linux

### Étape 1 : Mettre à jour les paquets

```bash
sudo apt update
sudo apt upgrade
```

### Étape 2 : Installer Java

```bash
sudo apt install default-jdk
```

Vérifier l'installation :

```bash
java -version
javac -version
```

### Étape 3 : Installer Maven (facultatif)

```bash
sudo apt install maven
```

Vérifier :

```bash
mvn -version
```

### Étape 4 : Installer CUPS

```bash
sudo apt install cups cups-client cups-filters
```

Démarrer et activer le service :

```bash
sudo systemctl enable --now cups
```

Vérifier son état :

```bash
sudo systemctl status cups
```

Vérifier que le planificateur fonctionne :

```bash
lpstat -r
```

Résultat attendu :

```text
scheduler is running
```

---

## 4. Configuration de l'imprimante

Une imprimante doit être installée et configurée dans CUPS avant de pouvoir imprimer.

### Vérifier les imprimantes configurées

```bash
lpstat -p
```

### Vérifier l'imprimante par défaut

```bash
lpstat -d
```

### Afficher les périphériques disponibles

```bash
lpinfo -v
```

### Ajouter une imprimante

1. Connecter l'imprimante au PC ou au réseau.
2. Ouvrir l'interface CUPS dans un navigateur :

   http://localhost:631

3. Accéder à l'administration.
4. Choisir l'ajout d'une imprimante.
5. Sélectionner le périphérique et son pilote ou sa configuration compatible.
6. Terminer l'installation.

Les étapes exactes dépendent de la marque, du modèle et du type de connexion de l'imprimante.

### Définir une imprimante par défaut

```bash
lpoptions -d NOM_IMPRIMANTE
```

Remplacer `NOM_IMPRIMANTE` par le nom réel de l'imprimante.

---

## 5. Structure du module Java

Fichiers principaux :

```text
JavaPrinter/
│
├── DetectionImprimante.java
│
├── ImprimanteService.java
│
└── README.md
```

### DetectionImprimante.java

Permet de rechercher les imprimantes accessibles depuis Java avec :

```java
PrintServiceLookup.lookupPrintServices(null, null);
```

### ImprimanteService.java

Contient la méthode principale :

```java
public void imprimerPDF(String cheminPDF)
```

Cette méthode reçoit le chemin du PDF et utilise la commande Linux `lp` pour envoyer le document à CUPS.

---

## 6. Fonctionnement de l'impression

Le traitement suit les étapes suivantes :

1. Vérifier que le fichier PDF existe.
2. Vérifier que le chemin correspond à un fichier.
3. Préparer la commande `lp`.
4. Fusionner les flux de sortie et d'erreur.
5. Démarrer le processus avec `ProcessBuilder`.
6. Lire les messages avec `BufferedReader`.
7. Récupérer le code de retour avec `waitFor()`.
8. Signaler le résultat du traitement.

Exemple de commande Linux :

```bash
lp /chemin/vers/examen.pdf
```

### Gestion des erreurs

Les exceptions principales utilisées sont :

- `IOException` : problème de lancement du processus ou d'entrée/sortie.
- `InterruptedException` : interruption pendant l'attente de la fin du processus.

**Important :** un code de retour égal à zéro indique que la commande s'est terminée sans erreur signalée. Cela ne garantit pas que le document a été physiquement imprimé.

---

## 7. Intégration avec les autres modules

Le module d'impression est indépendant du module de génération PDF.

Exemple d'appel depuis un autre module Java :

```java
ImprimanteService service = new ImprimanteService();

String cheminPDF = "/home/utilisateur/Documents/examen.pdf";

service.imprimerPDF(cheminPDF);
```

Le module qui génère le PDF doit simplement transmettre son chemin à la méthode.

Il n'est pas nécessaire de modifier `ImprimanteService.java` lorsque le nom du PDF change.

### Contrat entre les modules

**Entrée :**
- Un chemin vers un fichier PDF existant et accessible en lecture.

**Sortie :**
- Un message de confirmation ou d'erreur.
- Un code de retour de la commande d'impression.

---

## 8. Tests

### Test 1 : Vérifier CUPS

```bash
lpstat -r
```

### Test 2 : Vérifier les imprimantes

```bash
lpstat -p
```

### Test 3 : Envoyer un PDF à l'imprimante

```bash
lp document.pdf
```

### Test 4 : Consulter la file d'attente

```bash
lpstat -o
```

### Test 5 : Consulter les travaux terminés ou en cours

```bash
lpstat -W all -o
```

Pour valider réellement le fonctionnement, utiliser un PDF valide et une imprimante configurée.

---

## 9. Dépannage

| Problème | Solution |
|---|---|
| `lp: command not found` | Installer `cups-client`. |
| `scheduler is not running` | Démarrer CUPS avec `sudo systemctl start cups`. |
| `Aucune destination ajoutée` | Ajouter une imprimante dans CUPS. |
| `no system default destination` | Définir une imprimante par défaut ou préciser `-d NOM_IMPRIMANTE`. |
| `PDF introuvable` | Vérifier le chemin transmis par le module générateur. |
| Erreur de permission | Vérifier les droits de lecture du PDF et les autorisations CUPS. |

---

## 10. Limites et état des tests

Le code a été développé et compilé dans l'environnement Kali Linux.

Les vérifications réalisées :
- Installation de Java.
- Installation de Maven.
- Installation et démarrage de CUPS.
- Détection des imprimantes avec Java.
- Préparation du service d'impression et de la gestion des erreurs.

**Test matériel restant à effectuer :** connecter une imprimante réelle à l'école, la configurer dans CUPS et vérifier l'impression d'un PDF valide.

---

## 11. Conclusion

Ce module fournit une interface simple permettant aux autres modules Java de demander l'impression d'un PDF sans connaître les détails techniques du système CUPS.

Son architecture indépendante facilite l'intégration dans le projet collectif et permet de réutiliser le service pour différents documents PDF.
