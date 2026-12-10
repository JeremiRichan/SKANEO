/* Ceci est l'entité de la table EDT créé par (RATODISOA Jeremi Richan Tossy)*/

package com.model;

/** Table edt (emploi du temps). */
public class Edt
{
    private String horaire;
    private String codeMatiere;

    public Edt() {}

    public Edt(String horaire, String codeMatiere)
    {
        this.horaire = horaire;
        this.codeMatiere = codeMatiere;
    }

    public String getHoraire() {
        return horaire; 
    }
    
    public void setHoraire(String horaire) { 
        this.horaire = horaire; 
    }
    
    public String getCodeMatiere() {
        return codeMatiere; 
    }
    
    public void setCodeMatiere(String codeMatiere) { 
        this.codeMatiere = codeMatiere; 
    }

    @Override
    public String toString()
    {
        return horaire + " -> " + codeMatiere;
    }
}
