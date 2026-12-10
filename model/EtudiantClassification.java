package com.model;

/* Résultat de la jointure etudiants + classifications. */
public class EtudiantClassification
{
    private final Etudiant etudiant;
    private final Classification classification;

    public EtudiantClassification(Etudiant etudiant, Classification classification)
    {
        this.etudiant = etudiant;
        this.classification = classification;
    }

    public Etudiant getEtudiant() 
    { 
        return etudiant; 
    }
    public Classification getClassification() 
    { 
        return classification; 
    }

    @Override
    public String toString()
    {
        return etudiant.getNumInscription() + " | " + etudiant.getNom() + " " + etudiant.getPrenom()
             + " | " + classification.getNiveau() + " | " + classification.getParcours()
             + " | " + classification.getCodeRedoublement() + " | " + classification.getAnneeUniversitaire();
    }
}
