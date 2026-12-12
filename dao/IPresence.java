/* Ici C'est la declaration de l'interface de Presence (RATODISOA Jeremi Richan Tossy)*/

package com.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.model.Presence;

/** Accès à la table presences (clé : séance idEdt + numéro d'inscription). */
public interface IPresence
{
    /** Si le status est null, la base met "Present". */
    void inserer(Presence presence) throws SQLException;

    /** Change le status : "Present", "Absent" ou "Retard". */
    boolean modifierStatus(int idEdt, String numInscription, String status) throws SQLException;

    boolean supprimer(int idEdt, String numInscription) throws SQLException;

    Optional<Presence> trouver(int idEdt, String numInscription) throws SQLException;

    /** Les présences de tous les étudiants à une séance. */
    List<Presence> trouverParSeance(int idEdt) throws SQLException;

    List<Presence> trouverParEtudiant(String numInscription) throws SQLException;

    List<Presence> trouverTous() throws SQLException;
}
