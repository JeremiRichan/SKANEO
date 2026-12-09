package com.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dao.INote;
import com.model.Note;

public class NoteDAO extends BaseDAO implements INote
{
    private static final String SELECT =
        "SELECT id_note, num_inscription, code_matiere, valeur_note, coefficient, "
      + "session_ou_type, date_evaluation FROM notes";

    @Override
    public void inserer(Note n) throws SQLException
    {
        // date_evaluation : si null, la base met la date du jour
        String sql = "INSERT INTO notes (num_inscription, code_matiere, valeur_note, coefficient, "
                   + "session_ou_type, date_evaluation) "
                   + "VALUES (?, ?, ?, ?, ?, COALESCE(?, CURRENT_DATE)) RETURNING id_note, date_evaluation";
        try (Connection cx = connexion(); PreparedStatement ps = cx.prepareStatement(sql))
        {
            ps.setString(1, n.getNumInscription());
            ps.setString(2, n.getCodeMatiere());
            ps.setDouble(3, n.getValeurNote());
            setDoubleOuNull(ps, 4, n.getCoefficient());
            ps.setString(5, n.getSessionOuType());
            if (n.getDateEvaluation() == null)
            {
                ps.setNull(6, Types.DATE);
            }
            else
            {
                ps.setDate(6, versSql(n.getDateEvaluation()));
            }
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    n.setIdNote(rs.getInt("id_note"));
                    n.setDateEvaluation(versLocal(rs.getDate("date_evaluation")));
                }
            }
        }
    }

    @Override
    public boolean modifier(Note n) throws SQLException
    {
        String sql = "UPDATE notes SET num_inscription = ?, code_matiere = ?, valeur_note = ?, "
                   + "coefficient = ?, session_ou_type = ?, date_evaluation = COALESCE(?, date_evaluation) "
                   + "WHERE id_note = ?";
        try (Connection cx = connexion(); PreparedStatement ps = cx.prepareStatement(sql))
        {
            ps.setString(1, n.getNumInscription());
            ps.setString(2, n.getCodeMatiere());
            ps.setDouble(3, n.getValeurNote());
            setDoubleOuNull(ps, 4, n.getCoefficient());
            ps.setString(5, n.getSessionOuType());
            if (n.getDateEvaluation() == null)
            {
                ps.setNull(6, Types.DATE);
            }
            else
            {
                ps.setDate(6, versSql(n.getDateEvaluation()));
            }
            ps.setInt(7, n.getIdNote());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(int idNote) throws SQLException
    {
        try (Connection cx = connexion();
             PreparedStatement ps = cx.prepareStatement("DELETE FROM notes WHERE id_note = ?"))
        {
            ps.setInt(1, idNote);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Note> trouverParId(int idNote) throws SQLException
    {
        try (Connection cx = connexion();
             PreparedStatement ps = cx.prepareStatement(SELECT + " WHERE id_note = ?"))
        {
            ps.setInt(1, idNote);
            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Note> trouverParEtudiant(String numInscription) throws SQLException
    {
        return lister(SELECT + " WHERE num_inscription = ? ORDER BY date_evaluation, id_note", numInscription);
    }

    @Override
    public List<Note> trouverParMatiere(String codeMatiere) throws SQLException
    {
        return lister(SELECT + " WHERE code_matiere = ? ORDER BY num_inscription, id_note", codeMatiere);
    }

    @Override
    public List<Note> trouverTous() throws SQLException
    {
        return lister(SELECT + " ORDER BY id_note");
    }

    @Override
    public Double calculerMoyenne(String numInscription) throws SQLException
    {
        String sql = "SELECT SUM(n.valeur_note * COALESCE(n.coefficient, m.coefficient)) "
                   + "     / NULLIF(SUM(COALESCE(n.coefficient, m.coefficient)), 0) AS moyenne "
                   + "FROM notes n JOIN matieres m ON m.code_matiere = n.code_matiere "
                   + "WHERE n.num_inscription = ?";
        try (Connection cx = connexion(); PreparedStatement ps = cx.prepareStatement(sql))
        {
            ps.setString(1, numInscription);
            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next() ? getDoubleOuNull(rs, "moyenne") : null;
            }
        }
    }

    // ---- outils internes ----
    private List<Note> lister(String sql, String... parametres) throws SQLException
    {
        List<Note> resultat = new ArrayList<>();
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

    private static Note mapper(ResultSet rs) throws SQLException
    {
        Note n = new Note();
        n.setIdNote(rs.getInt("id_note"));
        n.setNumInscription(rs.getString("num_inscription"));
        n.setCodeMatiere(rs.getString("code_matiere"));
        n.setValeurNote(rs.getDouble("valeur_note"));
        n.setCoefficient(getDoubleOuNull(rs, "coefficient"));
        n.setSessionOuType(rs.getString("session_ou_type"));
        n.setDateEvaluation(versLocal(rs.getDate("date_evaluation")));
        return n;
    }
}
