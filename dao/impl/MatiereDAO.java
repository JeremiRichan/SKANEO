package com.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dao.IMatiere;
import com.model.Matiere;

public class MatiereDAO extends BaseDAO implements IMatiere
{
    private static final String SELECT =
        "SELECT code_matiere, id_prof, nom_matiere, coefficient, type_matiere, niveau FROM matieres";

    @Override
    public void inserer(Matiere m) throws SQLException
    {
        String sql = "INSERT INTO matieres (code_matiere, id_prof, nom_matiere, coefficient, type_matiere, niveau) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cx = connexion(); PreparedStatement ps = cx.prepareStatement(sql))
        {
            ps.setString(1, m.getCodeMatiere());
            ps.setString(2, m.getIdProf());
            ps.setString(3, m.getNomMatiere());
            ps.setDouble(4, m.getCoefficient());
            ps.setString(5, m.getTypeMatiere());
            ps.setString(6, m.getNiveau());
            ps.executeUpdate();
        }
    }

    @Override
    public boolean modifier(Matiere m) throws SQLException
    {
        String sql = "UPDATE matieres SET id_prof = ?, nom_matiere = ?, coefficient = ?, "
                   + "type_matiere = ?, niveau = ? WHERE code_matiere = ?";
        try (Connection cx = connexion(); PreparedStatement ps = cx.prepareStatement(sql))
        {
            ps.setString(1, m.getIdProf());
            ps.setString(2, m.getNomMatiere());
            ps.setDouble(3, m.getCoefficient());
            ps.setString(4, m.getTypeMatiere());
            ps.setString(5, m.getNiveau());
            ps.setString(6, m.getCodeMatiere());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(String codeMatiere) throws SQLException
    {
        try (Connection cx = connexion();
             PreparedStatement ps = cx.prepareStatement("DELETE FROM matieres WHERE code_matiere = ?"))
        {
            ps.setString(1, codeMatiere);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Matiere> trouverParCode(String codeMatiere) throws SQLException
    {
        List<Matiere> liste = lister(SELECT + " WHERE code_matiere = ?", codeMatiere);
        return liste.isEmpty() ? Optional.empty() : Optional.of(liste.get(0));
    }

    @Override
    public List<Matiere> trouverParNiveau(String niveau) throws SQLException
    {
        return lister(SELECT + " WHERE niveau = ? ORDER BY code_matiere", niveau);
    }

    @Override
    public List<Matiere> trouverTous() throws SQLException
    {
        return lister(SELECT + " ORDER BY code_matiere");
    }

    // ---- outils internes ----
    private List<Matiere> lister(String sql, String... parametres) throws SQLException
    {
        List<Matiere> resultat = new ArrayList<>();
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
                    Matiere m = new Matiere();
                    m.setCodeMatiere(rs.getString("code_matiere"));
                    m.setIdProf(rs.getString("id_prof"));
                    m.setNomMatiere(rs.getString("nom_matiere"));
                    m.setCoefficient(rs.getDouble("coefficient"));
                    m.setTypeMatiere(rs.getString("type_matiere"));
                    m.setNiveau(rs.getString("niveau"));
                    resultat.add(m);
                }
            }
        }
        return resultat;
    }
}
