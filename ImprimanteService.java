
import java.io.File;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class ImprimanteService {

    public void imprimerPDF(String cheminPDF) {

        // 1. Vérifier le PDF
        File fichier = new File(cheminPDF);

        if (!fichier.exists() || !fichier.isFile()) {
            System.out.println("PDF introuvable");
            return;
        }

        try {
            // 2. Préparer la commande
            ProcessBuilder pb =
                new ProcessBuilder("lp", cheminPDF);

            // 3. Fusionner les flux
            pb.redirectErrorStream(true);

            // 4. Démarrer le processus
            Process processus = pb.start();

            // 5. Lire le résultat
            BufferedReader lecteur = new BufferedReader(
                new InputStreamReader(
                    processus.getInputStream()
                )
            );

            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                System.out.println(ligne);
            }

            lecteur.close();

            // 6. Récupérer le code de retour
            int code = processus.waitFor();

            if (code == 0) {
                System.out.println("Demande acceptée par CUPS");
            } else {
                System.out.println("Erreur d'impression");
            }

        } catch (IOException e) {
            System.out.println("Erreur : " + e.getMessage());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Opération interrompue");
        }
    }
}

