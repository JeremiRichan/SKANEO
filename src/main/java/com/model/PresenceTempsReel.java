package com.model;

/** Informations de présence que les tables fournies permettent de lire. */
public class PresenceTempsReel {
    private String numInscription;
    private String nom;
    private String prenom;
    private String status;

    public String getNumInscription() {
        return numInscription;
    }

    public void setNumInscription(String numInscription) {
        this.numInscription = numInscription;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /** Ces heures ne figurent pas dans la table presences fournie. */
    public String getHeureArrivee() {
        return null;
    }

    public String getHeureRemise() {
        return null;
    }
}
