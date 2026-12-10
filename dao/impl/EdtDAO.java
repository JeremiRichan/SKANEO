/*Ceci est l'implementation de tous les methodes declarer dans l'interface IEdt.java (RATODISOA Jeremi Richan Tossy)*/

package com.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dao.IEdt;
import com.model.Edt;

public class EdtDAO extends BaseDAO implements IEdt
{
    private static final String SELECT = "SELECT horaire, code_matiere FROM edt";

    @Override
    public void inserer(Edt edt) throws SQLException
    {
        try (Connection cx = connexion();
             PreparedStatement ps = cx.prepareStatement("INSERT INTO edt (horaire, code_matiere) VALUES (?, ?)"))
        {
            ps.setString(1, edt.getHoraire());
            ps.setString(2, edt.getCodeMatiere());
            ps.executeUpdate();
        }
    }

    @Override
    public boolean modifier(Edt edt) throws SQLException
    {
        try (Connection cx = connexion();
             PreparedStatement ps = cx.prepareStatement("UPDATE edt SET code_matiere = ? WHERE horaire = ?"))
        {
            ps.setString(1, edt.getCodeMatiere());
            ps.setString(2, edt.getHoraire());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(String horaire) throws SQLException
    {
        try (Connection cx = connexion();
             PreparedStatement ps = cx.prepareStatement("DELETE FROM edt WHERE horaire = ?"))
        {
            ps.setString(1, horaire);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Edt> trouverParHoraire(String horaire) throws SQLException
    {
        List<Edt> liste = lister(SELECT + " WHERE horaire = ?", horaire);
        return liste.isEmpty() ? Optional.empty() : Optional.of(liste.get(0));
    }

    @Override
    public List<Edt> trouverParMatiere(String codeMatiere) throws SQLException
    {
        return lister(SELECT + " WHERE code_matiere = ? ORDER BY horaire", codeMatiere);
    }

    @Override
    public List<Edt> trouverTous() throws SQLException
    {
        return lister(SELECT + " ORDER BY horaire");
    }

    // ---- outils internes ----
    private List<Edt> lister(String sql, String... parametres) throws SQLException
    {
        List<Edt> resultat = new ArrayList<>();
        try (Connection cx = connexion(); PreparedStatement ps = cx.prepareStatement(sql))
        {
            for (int i = 0; i < parametres.length; i++)
            {
                ps.setString(i + 1, parametres[i]);
            }
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    resultat.add(new Edt(rs.getString("horaire"), rs.getString("code_matiere")));
                }
            }
        }
        return resultat;
    }
}
