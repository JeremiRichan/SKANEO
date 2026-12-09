package com.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.model.Classification;
import com.model.EtudiantClassification;

/** Accès à la table classifications. */
public interface IClassification
{
    /** Insère la ligne et renseigne l'identifiant généré dans l'objet. */
    void inserer(Classification classification) throws SQLException;

    boolean modifier(Classification classification) throws SQLException;

    boolean supprimer(int idClassification) throws SQLException;

    Optional<Classification> trouverParId(int idClassification) throws SQLException;

    List<Classification> trouverParEtudiant(String numInscription) throws SQLException;

    List<Classification> trouverParNiveau(String niveau) throws SQLException;

    List<Classification> trouverTous() throws SQLException;

    /** Jointure : chaque étudiant avec sa classification. */
    List<EtudiantClassification> listerEtudiantsAvecClassification() throws SQLException;
}
