/*Ici c'est la declaration de la classe EDT (RATODISOA Jeremi Richan Tossy)*/

package com.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Table edt (emploi du temps) : une ligne = une séance (heures + date + matière). */
public class Edt
{
    /** Format d'affichage de la date : jj-mm-aa (ex : 14-12-26). */
    public static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd-MM-yy");

    private int idEdt;                   
    private String horaire;              
    private String codeMatiere;
    private LocalDate dateMatiere;

    public Edt() {}

    public Edt(String horaire, String codeMatiere, LocalDate dateMatiere)
    {
        this.horaire = horaire;
        this.codeMatiere = codeMatiere;
        this.dateMatiere = dateMatiere;
    }

    /** Lit une date écrite au format jj-mm-aa (ex : "14-12-26" donne le 14 décembre 2026). */
    public static LocalDate lireDate(String texte)
    {
        return LocalDate.parse(texte.trim(), FORMAT_DATE);
    }

    public int getIdEdt() { 
        return idEdt; 
    }
    
    public void setIdEdt(int idEdt) { 
        this.idEdt = idEdt; 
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
    
    public LocalDate getDateMatiere() {
        return dateMatiere; 
    }
    
    public void setDateMatiere(LocalDate dateMatiere) { 
        this.dateMatiere = dateMatiere; 
    }

    /** La date au format jj-mm-aa, ou "" si elle n'est pas renseignée. */
    public String getDateFormatee()
    {
        return dateMatiere == null ? "" : dateMatiere.format(FORMAT_DATE);
    }

    @Override
    public String toString()
    {
        return "#" + idEdt + " | " + getDateFormatee() + " | " + horaire + " | " + codeMatiere;
    }
}
