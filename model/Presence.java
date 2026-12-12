/* Ici c'est la declaration de la classe Presence (RATODISOA Jeremi Richan Tossy)*/

package com.model;

/** Table presences : la présence d'un étudiant à une séance de l'emploi du temps. */
public class Presence
{
    private int idEdt;                   // la séance (table edt)
    private String numInscription;
    private String status;               // "Present", "Absent" ou "Retard"

    public Presence() {}

    public Presence(int idEdt, String numInscription, String status)
    {
        this.idEdt = idEdt;
        this.numInscription = numInscription;
        this.status = status;
    }

    public int getIdEdt() { 
        return idEdt; 
    }
    
    public void setIdEdt(int idEdt) {
        this.idEdt = idEdt; 
    }
    
    public String getNumInscription() { 
        return numInscription; 
    }

    public void setNumInscription(String numInscription) {
        this.numInscription = numInscription; 
    }
    
    public String getStatus() {
        return status; 
    }
    
    public void setStatus(String status) { 
        this.status = status; 
    }

    @Override
    public String toString()
    {
        return "séance #" + idEdt + " | " + numInscription + " | " + status;
    }
}
