package com.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dao.IClassification;
import com.model.Classification;
import com.model.Etudiant;
import com.model.EtudiantClassification;

public class ClassificationDAO extends BaseDAO implements IClassification
{
    private static final String SELECT =
        "SELECT id_classification, num_inscription, mention, parcours, niveau, "
      + "code_redoublement, annee_universitaire FROM classifications";

    @Override
    public void inserer(Classification c) throws SQLException
    {
        String sql = "INSERT INTO classifications "
                   + "(num_inscription, mention, parcours, niveau, code_redoublement, annee_universitaire) "
                   + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id_classification";
        try (Connection cx = connexion(); PreparedStatement ps = cx.prepareStatement(sql))
        {
            ps.setString(1, c.getNumInscription());
            ps.setString(2, c.getMention());
            ps.setString(3, c.getParcours());
            ps.setString(4, c.getNiveau());
            ps.setString(5, c.getCodeRedoublement());
            ps.setString(6, c.getAnneeUniversitaire());
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    c.setIdClassification(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public boolean modifier(Classification c) throws SQLException
    {
        String sql = "UPDATE classifications SET num_inscription = ?, mention = ?, parcours = ?, "
                   + "niveau = ?, code_redoublement = ?, annee_universitaire = ? "
                   + "WHERE id_classification = ?";
        try (Connection cx = connexion(); PreparedStatement ps = cx.prepareStatement(sql))
        {
            ps.setString(1, c.getNumInscription());
            ps.setString(2, c.getMention());
            ps.setString(3, c.getParcours());
            ps.setString(4, c.getNiveau());
            ps.setString(5, c.getCodeRedoublement());
            ps.setString(6, c.getAnneeUniversitaire());
            ps.setInt(7, c.getIdClassification());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(int idClassification) throws SQLException
    {
        try (Connection cx = connexion();
             PreparedStatement ps = cx.prepareStatement("DELETE FROM classifications WHERE id_classification = ?"))
        {
            ps.setInt(1, idClassification);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Classification> trouverParId(int idClassification) throws SQLException
    {
        try (Connection cx = connexion();
             PreparedStatement ps = cx.prepareStatement(SELECT + " WHERE id_classification = ?"))
        {
            ps.setInt(1, idClassification);
            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Classification> trouverParEtudiant(String numInscription) throws SQLException
    {
        return lister(SELECT + " WHERE num_inscription = ? ORDER BY annee_universitaire", numInscription);
    }

    @Override
    public List<Classification> trouverParNiveau(String niveau) throws SQLException
    {
        return lister(SELECT + " WHERE niveau = ? ORDER BY num_inscription", niveau);
    }

    @Override
    public List<Classification> trouverTous() throws SQLException
    {
        return lister(SELECT + " ORDER BY num_inscription, annee_universitaire");
    }

    @Override
    public List<EtudiantClassification> listerEtudiantsAvecClassification() throws SQLException
    {
        String sql = "SELECT e.num_inscription, e.nom, e.prenom, e.sexe, e.date_naissance, "
                   + "c.id_classification, c.mention, c.parcours, c.niveau, "
                   + "c.code_redoublement, c.annee_universitaire "
                   + "FROM etudiants e JOIN classifications c ON c.num_inscription = e.num_inscription "
                   + "ORDER BY c.niveau, e.nom, e.prenom";
        List<EtudiantClassification> resultat = new ArrayList<>();
        try (Connection cx = connexion();
             Statement st = cx.createStatement();
             ResultSet rs = st.executeQuery(sql))
        {
            while (rs.next())
            {
                Etudiant e = EtudiantDAO.mapper(rs);
                Classification c = mapper(rs);
                resultat.add(new EtudiantClassification(e, c));
            }
        }
        return resultat;
    }

    // ---- outils internes ----
    private List<Classification> lister(String sql, String... parametres) throws SQLException
    {
        List<Classification> resultat = new ArrayList<>();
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

    private static Classification mapper(ResultSet rs) throws SQLException
    {
        Classification c = new Classification();
        c.setIdClassification(rs.getInt("id_classification"));
        c.setNumInscription(rs.getString("num_inscription"));
        c.setMention(rs.getString("mention"));
        c.setParcours(rs.getString("parcours"));
        c.setNiveau(rs.getString("niveau"));
        c.setCodeRedoublement(rs.getString("code_redoublement"));
        c.setAnneeUniversitaire(rs.getString("annee_universitaire"));
        return c;
    }
}
