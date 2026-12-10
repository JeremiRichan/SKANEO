package com.model;

/* Table matieres. */
public class Matiere
{
    private String codeMatiere;
    private String idProf;               
    private String nomMatiere;
    private double coefficient;
    private String typeMatiere;          
    private String niveau;

    public Matiere() {}

    public String getCodeMatiere() 
    { 
        return codeMatiere; 
    }
    public void setCodeMatiere(String codeMatiere) 
    { 
        this.codeMatiere = codeMatiere; 
    }
    public String getIdProf() 
    { 
        return idProf; 
    }
    public void setIdProf(String idProf) 
    { 
        this.idProf = idProf; 
    }
    public String getNomMatiere() 
    { 
        return nomMatiere; 
    }
    public void setNomMatiere(String nomMatiere) 
    { 
        this.nomMatiere = nomMatiere; 
    }
    public double getCoefficient() 
    { 
        return coefficient; 
    }
    public void setCoefficient(double coefficient) 
    { 
        this.coefficient = coefficient; 
    }
    public String getTypeMatiere() 
    { 
        return typeMatiere; 
    }
    public void setTypeMatiere(String typeMatiere) 
    { 
        this.typeMatiere = typeMatiere; 
    }
    public String getNiveau() 
    { 
        return niveau; 
    }
    public void setNiveau(String niveau) 
    { 
        this.niveau = niveau; 
    }

    @Override
    public String toString()
    {
        return codeMatiere + " | " + nomMatiere + " | coef " + coefficient + " | " + niveau;
    }
}
