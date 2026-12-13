package com.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.model.AuditEntree;

public class AuditDAO {
    private static final String SELECT = """
            SELECT id, date_action, acteur, type_action, entite, reference, details, adresse_ip
            FROM audit_log
            WHERE 1 = 1
            """;

    public void inserer(Connection connexion, String acteur, String typeAction, String entite,
            String reference, String details, String adresseIp) throws SQLException {
        String sql = """
                INSERT INTO audit_log (acteur, type_action, entite, reference, details, adresse_ip)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setString(1, acteur);
            requete.setString(2, typeAction);
            requete.setString(3, entite);
            requete.setString(4, reference);
            requete.setString(5, details);
            requete.setString(6, adresseIp);
            requete.executeUpdate();
        }
    }

    public List<AuditEntree> lister(Connection connexion, String typeAction, String reference,
            int limite, int decalage) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT);
        List<String> filtres = new ArrayList<>();
        if (typeAction != null && !typeAction.isBlank()) {
            sql.append(" AND type_action = ?");
            filtres.add(typeAction);
        }
        if (reference != null && !reference.isBlank()) {
            sql.append(" AND reference = ?");
            filtres.add(reference);
        }
        sql.append(" ORDER BY date_action DESC, id DESC LIMIT ? OFFSET ?");

        List<AuditEntree> entrees = new ArrayList<>();
        try (PreparedStatement requete = connexion.prepareStatement(sql.toString())) {
            int position = 1;
            for (String filtre : filtres) {
                requete.setString(position++, filtre);
            }
            requete.setInt(position++, limite);
            requete.setInt(position, decalage);
            try (ResultSet lignes = requete.executeQuery()) {
                while (lignes.next()) {
                    entrees.add(lireEntree(lignes));
                }
            }
        }
        return entrees;
    }

    private AuditEntree lireEntree(ResultSet ligne) throws SQLException {
        return new AuditEntree(ligne.getLong("id"), ligne.getObject("date_action", LocalDateTime.class),
                ligne.getString("acteur"), ligne.getString("type_action"), ligne.getString("entite"),
                ligne.getString("reference"), ligne.getString("details"), ligne.getString("adresse_ip"));
    }
}
