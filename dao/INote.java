package com.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.model.Note;

/** Accès à la table notes. */
public interface INote
{
    /** Insère la note et renseigne l'identifiant généré dans l'objet. */
    void inserer(Note note) throws SQLException;

    boolean modifier(Note note) throws SQLException;

    boolean supprimer(int idNote) throws SQLException;

    Optional<Note> trouverParId(int idNote) throws SQLException;

    List<Note> trouverParEtudiant(String numInscription) throws SQLException;

    List<Note> trouverParMatiere(String codeMatiere) throws SQLException;

    List<Note> trouverTous() throws SQLException;

    /**
     * Moyenne pondérée d'un étudiant (note x coefficient). Si la note n'a pas de
     * coefficient, celui de la matière est utilisé.
     * @return la moyenne, ou null si l'étudiant n'a aucune note
     */
    Double calculerMoyenne(String numInscription) throws SQLException;
}
