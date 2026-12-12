/*Ici c'est l'implementation de l'interface EDT (RATODISOA Jeremi Richan Tossy)*/

package com.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dao.IEdt;
import com.model.Edt;

public class EdtDAO extends BaseDAO implements IEdt
{
    private static final String SELECT = "SELECT e.id_edt, e.horaire, e.code_matiere, e.date_matiere FROM edt e";
    private static final String ORDRE = " ORDER BY e.date_matiere, e.horaire, e.code_matiere";

    @Override
    public void inserer(Edt edt) throws SQLException
    {
        String sql = "INSERT INTO edt (horaire, code_matiere, date_matiere) VALUES (?, ?, ?) RETURNING id_edt";
        try (Connection cx = connexion(); PreparedStatement ps = cx.prepareStatement(sql))
        {
            ps.setString(1, edt.getHoraire());
            ps.setString(2, edt.getCodeMatiere());
            ps.setDate(3, versSql(edt.getDateMatiere()));
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    edt.setIdEdt(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public boolean modifier(Edt edt) throws SQLException
    {
        String sql = "UPDATE edt SET horaire = ?, code_matiere = ?, date_matiere = ? WHERE id_edt = ?";
        try (Connection cx = connexion(); PreparedStatement ps = cx.prepareStatement(sql))
        {
            ps.setString(1, edt.getHoraire());
            ps.setString(2, edt.getCodeMatiere());
            ps.setDate(3, versSql(edt.getDateMatiere()));
            ps.setInt(4, edt.getIdEdt());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(int idEdt) throws SQLException
    {
        try (Connection cx = connexion();
             PreparedStatement ps = cx.prepareStatement("DELETE FROM edt WHERE id_edt = ?"))
        {
            ps.setInt(1, idEdt);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Edt> trouverParId(int idEdt) throws SQLException
    {
        try (Connection cx = connexion();
             PreparedStatement ps = cx.prepareStatement(SELECT + " WHERE e.id_edt = ?"))
        {
            ps.setInt(1, idEdt);
            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Edt> trouverParHoraire(String horaire) throws SQLException
    {
        return lister(SELECT + " WHERE e.horaire = ?" + ORDRE, horaire);
    }

    @Override
    public List<Edt> trouverParMatiere(String codeMatiere) throws SQLException
    {
        return lister(SELECT + " WHERE e.code_matiere = ?" + ORDRE, codeMatiere);
    }

    @Override
    public List<Edt> trouverParDate(LocalDate date) throws SQLException
    {
        List<Edt> resultat = new ArrayList<>();
        try (Connection cx = connexion();
             PreparedStatement ps = cx.prepareStatement(SELECT + " WHERE e.date_matiere = ?" + ORDRE))
        {
            ps.setDate(1, versSql(date));
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    resultat.add(mapper(rs));
                }
            }
        }
        return resultat;
    }

    @Override
    public List<Edt> trouverParNiveau(String niveau) throws SQLException
    {
        return lister(SELECT + " JOIN matieres m ON m.code_matiere = e.code_matiere WHERE m.niveau = ?" + ORDRE, niveau);
    }

    @Override
    public List<Edt> trouverTous() throws SQLException
    {
        return lister(SELECT + ORDRE);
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
                    resultat.add(mapper(rs));
                }
            }
        }
        return resultat;
    }

    private static Edt mapper(ResultSet rs) throws SQLException
    {
        Edt e = new Edt(rs.getString("horaire"), rs.getString("code_matiere"), versLocal(rs.getDate("date_matiere")));
        e.setIdEdt(rs.getInt("id_edt"));
        return e;
    }
}
