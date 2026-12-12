/* Ici c'est la declaration de l'interface Edt (RATODISOA Jeremi Richan Tossy)*/

package com.dao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.model.Edt;

/** Accès à la table edt (emploi du temps). */
public interface IEdt
{
    /** Insère la séance et renseigne l'identifiant généré dans l'objet. */
    void inserer(Edt edt) throws SQLException;

    /** Modifie l'horaire, la matière et la date de la séance (identifiée par idEdt). */
    boolean modifier(Edt edt) throws SQLException;

    /** Supprime aussi les présences de cette séance. */
    boolean supprimer(int idEdt) throws SQLException;

    Optional<Edt> trouverParId(int idEdt) throws SQLException;

    /** Toutes les séances qui ont ces heures (ex : "09h-11h"), à toutes les dates. */
    List<Edt> trouverParHoraire(String horaire) throws SQLException;

    List<Edt> trouverParMatiere(String codeMatiere) throws SQLException;

    List<Edt> trouverParDate(LocalDate date) throws SQLException;

    /** Emploi du temps d'un niveau (ex : "L2"), classé par date puis par heures. */
    List<Edt> trouverParNiveau(String niveau) throws SQLException;

    List<Edt> trouverTous() throws SQLException;
}
