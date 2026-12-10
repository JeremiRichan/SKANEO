/*Ceci est le code de declaration de tous les methodes utlisé vers la table EDT (RATODISOA Jeremi Richan Tossy)*/
package com.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.model.Edt;


public interface IEdt
{
    void inserer(Edt edt) throws SQLException;

    boolean modifier(Edt edt) throws SQLException;

    boolean supprimer(String horaire) throws SQLException;

    Optional<Edt> trouverParHoraire(String horaire) throws SQLException;

    List<Edt> trouverParMatiere(String codeMatiere) throws SQLException;

    List<Edt> trouverTous() throws SQLException;
}
