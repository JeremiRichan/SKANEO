
import javax.print.PrintService;
import javax.print.PrintServiceLookup;

public class DetectionImprimante
  {

    public static void main(String[] args)
      {

        System.out.println("=== DETECTION DES IMPRIMANTES ===");

        PrintService[] imprimantes =
            PrintServiceLookup.lookupPrintServices(null, null);

        if (imprimantes.length == 0)
        {
            System.out.println("Aucune imprimante detectee.");
        }
         else
         {
            for (PrintService imprimante : imprimantes)
            {
                System.out.println(
                    "Imprimante : " + imprimante.getName()
                );
            }
         }
      }
   }
