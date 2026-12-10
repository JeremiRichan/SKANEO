package com.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.model.Note;

/* Accès à la table notes. */
public interface INote
{
    /* Insère la note et renseigne l'identifiant généré dans l'objet. */
    void inserer(Note note) throws SQLException;

    boolean modifier(Note note) throws SQLException;

    boolean supprimer(int idNote) throws SQLException;

    Optional<Note> trouverParId(int idNote) throws SQLException;

    List<Note> trouverParEtudiant(String numInscription) throws SQLException;

    List<Note> trouverParMatiere(String codeMatiere) throws SQLException;

    List<Note> trouverTous() throws SQLException;
    
    Double calculerMoyenne(String numInscription) throws SQLException;
}
