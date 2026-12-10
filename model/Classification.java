package com.model;

/* Table classifications (une ligne par étudiant et par année universitaire). */
public class Classification
{
    private int idClassification;        
    private String numInscription;
    private String mention;
    private String parcours;
    private String niveau;
    private String codeRedoublement;    
    private String anneeUniversitaire;  

    public Classification() {}

    public int getIdClassification() 
    { 
        return idClassification; 
    }
    public void setIdClassification(int idClassification) 
    { 
        this.idClassification = idClassification; 
    }
    public String getNumInscription() 
    { 
        return numInscription; 
    }
    public void setNumInscription(String numInscription) 
    { 
        this.numInscription = numInscription; 
    }
    public String getMention() 
    { 
        return mention; 
    }
    public void setMention(String mention) 
    { 
        this.mention = mention; 
    }
    public String getParcours() 
    { 
        return parcours; 
    }
    public void setParcours(String parcours) 
    { 
        this.parcours = parcours; 
    }
    public String getNiveau() 
    { 
        return niveau; 
    }
    public void setNiveau(String niveau) 
    { 
        this.niveau = niveau; 
    }
    public String getCodeRedoublement() 
    { 
        return codeRedoublement; 
    }
    public void setCodeRedoublement(String codeRedoublement) 
    { 
        this.codeRedoublement = codeRedoublement;
    }
    public String getAnneeUniversitaire() 
    { 
        return anneeUniversitaire; 
    }
    public void setAnneeUniversitaire(String anneeUniversitaire) 
    { 
        this.anneeUniversitaire = anneeUniversitaire; 
    }

    @Override
    public String toString()
    {
        return "#" + idClassification + " | " + numInscription + " | " + mention + " | " + parcours
             + " | " + niveau + " | " + codeRedoublement + " | " + anneeUniversitaire;
    }
}
