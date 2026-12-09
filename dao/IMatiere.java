package com.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.model.Matiere;

/** Accès à la table matieres. */
public interface IMatiere
{
    void inserer(Matiere matiere) throws SQLException;

    boolean modifier(Matiere matiere) throws SQLException;

    /** Refusé tant que des notes utilisent la matière (ON DELETE RESTRICT). */
    boolean supprimer(String codeMatiere) throws SQLException;

    Optional<Matiere> trouverParCode(String codeMatiere) throws SQLException;

    List<Matiere> trouverParNiveau(String niveau) throws SQLException;

    List<Matiere> trouverTous() throws SQLException;
}
