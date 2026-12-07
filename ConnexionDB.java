import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

public class DatabaseConnection {

    private static final String CONFIG_PATH = "database.xml";

    public static Connection getConnection() throws Exception 
    {
        File xmlFile = new File(CONFIG_PATH);
        if (!xmlFile.exists()) 
        {
            throw new RuntimeException("Fichier de configuration introuvable : " + xmlFile.getAbsolutePath());
        }

        // Lecture sécurisée du fichier XML
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(xmlFile);
        doc.getDocumentElement().normalize();

        Element root = doc.getDocumentElement();
        String driver = getTagValue("driver", root);
        String url = getTagValue("url", root);
        String username = getTagValue("username", root);
        String password = getTagValue("password", root);

        // Chargement du pilote et connexion à PostgreSQL
        Class.forName(driver);
        return DriverManager.getConnection(url, username, password);
    }

    private static String getTagValue(String tag, Element element) 
    {
        return element.getElementsByTagName(tag).item(0).getTextContent().trim();
    }

    // Exemple de test rapide
    public static void main(String[] args) 
    {
        try (Connection conn = getConnection()) 
        {
            System.out.println("Connexion réussie à la base : " + conn.getCatalog());
        } 
        catch (SQLException e) 
        {
            System.err.println("Erreur SQL : " + e.getMessage());
        } 
        catch (Exception e) 
        {
            System.err.println("Erreur de chargement XML : " + e.getMessage());
        }
    }
}