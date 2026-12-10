package com.model;

import java.time.LocalDate;

/* Table notes. */
public class Note
{
    private int idNote;                  
    private String numInscription;
    private String codeMatiere;
    private double valeurNote;           
    private Double coefficient;        
    private String sessionOuType;       
    private LocalDate dateEvaluation;   

    public Note() {}

    public int getIdNote() 
    { 
        return idNote; 
    }
    public void setIdNote(int idNote) 
    { 
        this.idNote = idNote; 
    }
    public String getNumInscription() 
    { 
        return numInscription; 
    }
    public void setNumInscription(String numInscription) 
    { 
        this.numInscription = numInscription; 
    }
    public String getCodeMatiere() 
    { 
        return codeMatiere; 
    }
    public void setCodeMatiere(String codeMatiere) 
    { 
        this.codeMatiere = codeMatiere; 
    }
    public double getValeurNote() 
    { 
        return valeurNote; 
    }
    public void setValeurNote(double valeurNote) 
    { 
        this.valeurNote = valeurNote; 
 }
    public Double getCoefficient() 
    { 
        return coefficient; 
    }
    public void setCoefficient(Double coefficient) 
    { 
        this.coefficient = coefficient; 
    }
    public String getSessionOuType() 
    { 
        return sessionOuType; 
    }
    public void setSessionOuType(String sessionOuType) 
    { 
        this.sessionOuType = sessionOuType; 
    }
    public LocalDate getDateEvaluation() 
    { 
        return dateEvaluation; 
    }
    public void setDateEvaluation(LocalDate dateEvaluation) 
    { 
        this.dateEvaluation = dateEvaluation; 
    }

    @Override
    public String toString()
    {
        return "#" + idNote + " | " + numInscription + " | " + codeMatiere + " | " + valeurNote
             + "/20 | coef " + coefficient + " | " + sessionOuType + " | " + dateEvaluation;
    }
}
