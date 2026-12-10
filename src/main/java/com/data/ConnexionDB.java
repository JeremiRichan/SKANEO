package com.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

public class ConnexionDB {

    public static Connection getConnection() throws SQLException
    {
        Path chemin = fichierConfiguration();
        try
        {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            Element root = factory.newDocumentBuilder().parse(chemin.toFile()).getDocumentElement();

            Class.forName(getTagValue("driver", root));
            return DriverManager.getConnection(getTagValue("url", root),
                    getTagValue("username", root), getTagValue("password", root));
        }
        catch (IOException | ParserConfigurationException | SAXException | ClassNotFoundException e)
        {
            throw new SQLException("Impossible de charger la configuration JDBC depuis " + chemin, e);
        }
    }

    private static Path fichierConfiguration() {
        String explicite = System.getProperty("skaneo.database.config");
        if (explicite != null) {
            return Path.of(explicite).toAbsolutePath();
        }
        String tomcat = System.getProperty("catalina.base");
        if (tomcat != null) {
            Path configuration = Path.of(tomcat, "conf", "database.xml");
            if (Files.isRegularFile(configuration)) {
                return configuration;
            }
        }
        return Path.of("database.xml").toAbsolutePath();
    }

    private static String getTagValue(String tag, Element element) throws SQLException
    {
        Node valeur = element.getElementsByTagName(tag).item(0);
        if (valeur == null)
        {
            throw new SQLException("Balise JDBC manquante dans database.xml : " + tag);
        }
        return valeur.getTextContent().trim();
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
    }
}
