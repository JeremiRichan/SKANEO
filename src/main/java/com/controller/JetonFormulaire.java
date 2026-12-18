package com.controller;

import com.service.TokenGenerator;
import jakarta.servlet.http.HttpSession;

public final class JetonFormulaire {
    static final String ATTRIBUT = "examqr.csrf";
    private static final TokenGenerator GENERATEUR = new TokenGenerator();

    private JetonFormulaire() 
    {

    }

    public static String obtenir(HttpSession session) 
    {
        synchronized (session) 
        {
            String jeton = (String) session.getAttribute(ATTRIBUT);
            if (jeton == null) {
                jeton = GENERATEUR.generer();
                session.setAttribute(ATTRIBUT, jeton);
            }
            return jeton;
        }
    }
}
