package com.dao;

import com.model.PresenceTempsReel;
import com.model.SessionTempsReel;
import java.sql.SQLException;
import java.util.List;

/** Contrat de lecture du suivi des présences. */
public interface IAffichageTempsReel {
    SessionTempsReel trouverSession(String horaire) throws SQLException;
    List<PresenceTempsReel> trouverPresences(String horaire) throws SQLException;
    int compterStatut(String horaire, String status) throws SQLException;
}
