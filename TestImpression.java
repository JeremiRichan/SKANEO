
import java.util.Scanner;

public class TestImpression {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("=== TEST DU MODULE D'IMPRESSION ===");

        System.out.print("Entrez le chemin du PDF : ");
        String cheminPDF = scanner.nextLine();

        ImprimanteService service = new ImprimanteService();

        service.imprimerPDF(cheminPDF);

        scanner.close();
    }
}
