package com.test;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.data.ConnexionDB;

public class TestConnexionDB {

    public static void main(String[] args) {
        try (Connection connexion = ConnexionDB.getConnection())
        {
            System.out.println("\n[OK] Connexion réussie !");

            // Informations sur la connexion
            DatabaseMetaData metaData = connexion.getMetaData();

            System.out.println("Base de données : "
                    + connexion.getCatalog());

            System.out.println("Utilisateur : "
                    + metaData.getUserName());

            System.out.println("SGBD : "
                    + metaData.getDatabaseProductName());

            System.out.println("Version : "
                    + metaData.getDatabaseProductVersion());

            // Vérification du rôle et de la base
            String sql = "SELECT current_user, current_database()";

            try (PreparedStatement ps = connexion.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) 
                {
                    System.out.println("\nRôle connecté : "
                            + rs.getString("current_user"));

                    System.out.println("Base actuelle : "
                            + rs.getString("current_database"));
                }
            }

            // Vérification des tables
 
            String[] tables = {
                "etudiants",
                "classifications",
                "matieres",
                "notes"
            };

            for (String table : tables) 
            {
                String verification =
                    "SELECT EXISTS (" +
                    "SELECT 1 FROM information_schema.tables " +
                    "WHERE table_schema = 'public' " +
                    "AND table_name = ?" +
                    ")";

                try (PreparedStatement ps = connexion.prepareStatement(verification)) 
                {

                    ps.setString(1, table);

                    try (ResultSet rs = ps.executeQuery()) 
                    {
                        if (rs.next() && rs.getBoolean(1)) 
                        {
                            System.out.println("[OK] Table : " + table);
                        } 
                        else 
                        {
                            System.out.println("[ABSENTE] Table : " + table);
                        }
                    }
                }
            }

            String lecture = "SELECT COUNT(*) FROM etudiants";

            try (PreparedStatement ps = connexion.prepareStatement(lecture);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) 
                {
                    System.out.println(
                        "Nombre d'étudiants enregistrés : "
                        + rs.getInt(1)
                    );
                }
            }

            System.out.println(" test terminé !");

        } 
        catch (SQLException e) 
        {
            System.err.println("\n[ERREUR] Connexion ou requête échouée !");
            System.err.println("Message : " + e.getMessage());
            System.err.println("Code SQL : " + e.getSQLState());

            e.printStackTrace();
        }
    }
}
