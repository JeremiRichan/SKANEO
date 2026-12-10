package com.model;

/** Informations disponibles pour un horaire de cours/examen. */
public class SessionTempsReel {
    private String horaire;
    private String codeMatiere;
    private String nomMatiere;
    private String niveau;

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

    public String getNomMatiere() {
        return nomMatiere;
    }

    public void setNomMatiere(String nomMatiere) {
        this.nomMatiere = nomMatiere;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }

    // Le schéma fourni n'associe pas de mention, date, début ou durée à edt.
    public String getMention() {
        return null;
    }

    public String getDateExamen() {
        return null;
    }

    public String getHeureDebut() {
        return null;
    }

    public Integer getDureeMinutes() {
        return null;
    }
}
