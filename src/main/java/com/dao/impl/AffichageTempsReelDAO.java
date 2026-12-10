package com.dao.impl;

import com.dao.IAffichageTempsReel;
import com.data.ConnexionDB;
import com.model.PresenceTempsReel;
import com.model.SessionTempsReel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Accès en lecture aux informations de l'affichage temps réel. */
public class AffichageTempsReelDAO implements IAffichageTempsReel {

    @Override
    public SessionTempsReel trouverSession(String horaire) throws SQLException {
        String sql = "SELECT e.horaire, m.code_matiere, m.nom_matiere, m.niveau "
                + "FROM edt e JOIN matieres m ON m.code_matiere = e.code_matiere "
                + "WHERE e.horaire = ?";
        try (Connection connexion = ConnexionDB.getConnection();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setString(1, horaire);
            try (ResultSet ligne = requete.executeQuery()) {
                if (!ligne.next()) {
                    return null;
                }
                SessionTempsReel session = new SessionTempsReel();
                session.setHoraire(ligne.getString("horaire"));
                session.setCodeMatiere(ligne.getString("code_matiere"));
                session.setNomMatiere(ligne.getString("nom_matiere"));
                session.setNiveau(ligne.getString("niveau"));
                return session;
            }
        }
    }

    @Override
    public List<PresenceTempsReel> trouverPresences(String horaire) throws SQLException {
        String sql = "SELECT p.num_inscription, e.nom, e.prenom, p.status "
                + "FROM presences p JOIN etudiants e "
                + "ON e.num_inscription = p.num_inscription "
                + "WHERE p.horaire = ? ORDER BY e.nom, e.prenom, p.num_inscription";
        List<PresenceTempsReel> resultat = new ArrayList<>();
        try (Connection connexion = ConnexionDB.getConnection();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setString(1, horaire);
            try (ResultSet lignes = requete.executeQuery()) {
                while (lignes.next()) {
                    PresenceTempsReel presence = new PresenceTempsReel();
                    presence.setNumInscription(lignes.getString("num_inscription"));
                    presence.setNom(lignes.getString("nom"));
                    presence.setPrenom(lignes.getString("prenom"));
                    presence.setStatus(lignes.getString("status"));
                    resultat.add(presence);
                }
            }
        }
        return resultat;
    }

    @Override
    public int compterStatut(String horaire, String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM presences WHERE horaire = ? AND status = ?";
        try (Connection connexion = ConnexionDB.getConnection();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setString(1, horaire);
            requete.setString(2, status);
            try (ResultSet ligne = requete.executeQuery()) {
                return ligne.next() ? ligne.getInt(1) : 0;
            }
        }
    }
}
