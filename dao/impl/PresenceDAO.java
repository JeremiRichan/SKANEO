/*Ici c'est l'implementation de l'interface Presence (RATODISOA Jeremi Richan Tossy)*/

package com.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dao.IPresence;
import com.model.Presence;

public class PresenceDAO extends BaseDAO implements IPresence
{
    private static final String SELECT = "SELECT id_edt, num_inscription, status FROM presences";

    @Override
    public void inserer(Presence p) throws SQLException
    {
        String sql = "INSERT INTO presences (id_edt, num_inscription, status) "
                   + "VALUES (?, ?, COALESCE(?, 'Present'))";
        try (Connection cx = connexion(); PreparedStatement ps = cx.prepareStatement(sql))
        {
            ps.setInt(1, p.getIdEdt());
            ps.setString(2, p.getNumInscription());
            ps.setString(3, p.getStatus());
            ps.executeUpdate();
        }
    }

    @Override
    public boolean modifierStatus(int idEdt, String numInscription, String status) throws SQLException
    {
        String sql = "UPDATE presences SET status = ? WHERE id_edt = ? AND num_inscription = ?";
        try (Connection cx = connexion(); PreparedStatement ps = cx.prepareStatement(sql))
        {
            ps.setString(1, status);
            ps.setInt(2, idEdt);
            ps.setString(3, numInscription);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(int idEdt, String numInscription) throws SQLException
    {
        String sql = "DELETE FROM presences WHERE id_edt = ? AND num_inscription = ?";
        try (Connection cx = connexion(); PreparedStatement ps = cx.prepareStatement(sql))
        {
            ps.setInt(1, idEdt);
            ps.setString(2, numInscription);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Presence> trouver(int idEdt, String numInscription) throws SQLException
    {
        List<Presence> liste = lister(SELECT + " WHERE id_edt = ? AND num_inscription = ?",
                                      idEdt, numInscription);
        return liste.isEmpty() ? Optional.empty() : Optional.of(liste.get(0));
    }

    @Override
    public List<Presence> trouverParSeance(int idEdt) throws SQLException
    {
        return lister(SELECT + " WHERE id_edt = ? ORDER BY num_inscription", idEdt);
    }

    @Override
    public List<Presence> trouverParEtudiant(String numInscription) throws SQLException
    {
        return lister(SELECT + " WHERE num_inscription = ? ORDER BY id_edt", numInscription);
    }

    @Override
    public List<Presence> trouverTous() throws SQLException
    {
        return lister(SELECT + " ORDER BY id_edt, num_inscription");
    }

    // ---- outils internes ----
    private List<Presence> lister(String sql, Object... parametres) throws SQLException
    {
        List<Presence> resultat = new ArrayList<>();
        try (Connection cx = connexion(); PreparedStatement ps = cx.prepareStatement(sql))
        {
            for (int i = 0; i < parametres.length; i++)
            {
                ps.setObject(i + 1, parametres[i]);
            }
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    resultat.add(new Presence(rs.getInt("id_edt"),
                                              rs.getString("num_inscription"),
                                              rs.getString("status")));
                }
            }
        }
        return resultat;
    }
}
