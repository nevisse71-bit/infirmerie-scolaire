package mr.iscae.infirmerie.repository;

import mr.iscae.infirmerie.model.Etudiant;
import mr.iscae.infirmerie.model.Role;
import mr.iscae.infirmerie.model.Utilisateur;
import mr.iscae.infirmerie.util.DBConnection;

import java.sql.*;

public class EtudiantRepository {

    public Etudiant findById(Long id) throws SQLException {
        String sql = "SELECT e.*, u.email, u.nom, u.prenom, u.role, u.actif, u.date_creation " +
                     "FROM etudiant e JOIN utilisateur u ON e.utilisateur_id = u.id WHERE e.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetWithUser(rs);
                }
            }
        }
        return null;
    }

    public Etudiant findByUtilisateurId(Long utilisateurId) throws SQLException {
        String sql = "SELECT e.*, u.email, u.nom, u.prenom, u.role, u.actif, u.date_creation " +
                     "FROM etudiant e JOIN utilisateur u ON e.utilisateur_id = u.id WHERE e.utilisateur_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, utilisateurId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetWithUser(rs);
                }
            }
        }
        return null;
    }

    public Etudiant findByMatricule(String matricule) throws SQLException {
        String sql = "SELECT e.*, u.email, u.nom, u.prenom, u.role, u.actif, u.date_creation " +
                     "FROM etudiant e JOIN utilisateur u ON e.utilisateur_id = u.id WHERE e.matricule = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, matricule);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetWithUser(rs);
                }
            }
        }
        return null;
    }

    public Etudiant save(Etudiant e) throws SQLException {
        String sql = "INSERT INTO etudiant (utilisateur_id, matricule, classe, date_naissance, telephone) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, e.getUtilisateurId());
            ps.setString(2, e.getMatricule());
            ps.setString(3, e.getClasse());
            ps.setDate(4, e.getDateNaissance() != null ? Date.valueOf(e.getDateNaissance()) : null);
            ps.setString(5, e.getTelephone());
            ps.executeUpdate();
            
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    e.setId(keys.getLong(1));
                }
            }
        }
        return e;
    }

    private Etudiant mapResultSetWithUser(ResultSet rs) throws SQLException {
        Etudiant e = new Etudiant();
        e.setId(rs.getLong("id"));
        e.setUtilisateurId(rs.getLong("utilisateur_id"));
        e.setMatricule(rs.getString("matricule"));
        e.setClasse(rs.getString("classe"));
        Date dn = rs.getDate("date_naissance");
        if (dn != null) {
            e.setDateNaissance(dn.toLocalDate());
        }
        e.setTelephone(rs.getString("telephone"));
        
        // Map associated user
        Utilisateur u = new Utilisateur();
        u.setId(rs.getLong("utilisateur_id"));
        u.setEmail(rs.getString("email"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setRole(Role.valueOf(rs.getString("role")));
        u.setActif(rs.getBoolean("actif"));
        Timestamp ts = rs.getTimestamp("date_creation");
        if (ts != null) {
            u.setDateCreation(ts.toLocalDateTime());
        }
        e.setUtilisateur(u);
        
        return e;
    }
}
