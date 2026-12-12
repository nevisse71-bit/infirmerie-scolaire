package mr.iscae.infirmerie.repository;

import mr.iscae.infirmerie.model.*;
import mr.iscae.infirmerie.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservationRepository {

    public Reservation save(Reservation r) throws SQLException {
        String sql = "INSERT INTO reservation (etudiant_id, date_reservation, heure_demande, statut) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, r.getEtudiantId());
            ps.setDate(2, Date.valueOf(r.getDateReservation()));
            ps.setTime(3, Time.valueOf(r.getHeureDemande()));
            ps.setString(4, r.getStatut().name());
            ps.executeUpdate();
            
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    r.setId(keys.getLong(1));
                }
            }
        }
        return r;
    }

    public Reservation findById(Long id) throws SQLException {
        String sql = "SELECT r.*, e.matricule, e.classe, e.utilisateur_id, u.nom, u.prenom, u.email " +
                     "FROM reservation r " +
                     "JOIN etudiant e ON r.etudiant_id = e.id " +
                     "JOIN utilisateur u ON e.utilisateur_id = u.id " +
                     "WHERE r.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetFull(rs);
                }
            }
        }
        return null;
    }

    public List<Reservation> findByEtudiantId(Long etudiantId) throws SQLException {
        String sql = "SELECT r.*, e.matricule, e.classe, e.utilisateur_id, u.nom, u.prenom, u.email " +
                     "FROM reservation r " +
                     "JOIN etudiant e ON r.etudiant_id = e.id " +
                     "JOIN utilisateur u ON e.utilisateur_id = u.id " +
                     "WHERE r.etudiant_id = ? ORDER BY r.date_reservation DESC, r.heure_demande DESC";
        List<Reservation> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, etudiantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetFull(rs));
                }
            }
        }
        return list;
    }

    public Reservation findByEtudiantIdAndDate(Long etudiantId, LocalDate date) throws SQLException {
        String sql = "SELECT r.*, e.matricule, e.classe, e.utilisateur_id, u.nom, u.prenom, u.email " +
                     "FROM reservation r " +
                     "JOIN etudiant e ON r.etudiant_id = e.id " +
                     "JOIN utilisateur u ON e.utilisateur_id = u.id " +
                     "WHERE r.etudiant_id = ? AND r.date_reservation = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, etudiantId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetFull(rs);
                }
            }
        }
        return null;
    }

    public List<Reservation> findByDateAndStatut(LocalDate date, StatutReservation statut) throws SQLException {
        String sql = "SELECT r.*, e.matricule, e.classe, e.utilisateur_id, u.nom, u.prenom, u.email " +
                     "FROM reservation r " +
                     "JOIN etudiant e ON r.etudiant_id = e.id " +
                     "JOIN utilisateur u ON e.utilisateur_id = u.id " +
                     "WHERE r.date_reservation = ? AND r.statut = ? " +
                     "ORDER BY r.numero_passage ASC, r.heure_demande ASC";
        List<Reservation> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            ps.setString(2, statut.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetFull(rs));
                }
            }
        }
        return list;
    }

    public List<Reservation> findByDate(LocalDate date) throws SQLException {
        String sql = "SELECT r.*, e.matricule, e.classe, e.utilisateur_id, u.nom, u.prenom, u.email " +
                     "FROM reservation r " +
                     "JOIN etudiant e ON r.etudiant_id = e.id " +
                     "JOIN utilisateur u ON e.utilisateur_id = u.id " +
                     "WHERE r.date_reservation = ? " +
                     "ORDER BY r.numero_passage ASC, r.heure_demande ASC";
        List<Reservation> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetFull(rs));
                }
            }
        }
        return list;
    }

    public List<Reservation> findApprovedByDate(LocalDate date) throws SQLException {
        String sql = "SELECT r.*, e.matricule, e.classe, e.utilisateur_id, u.nom, u.prenom, u.email " +
                     "FROM reservation r " +
                     "JOIN etudiant e ON r.etudiant_id = e.id " +
                     "JOIN utilisateur u ON e.utilisateur_id = u.id " +
                     "WHERE r.date_reservation = ? AND r.statut IN ('ACCEPTEE', 'EN_COURS', 'TERMINEE') " +
                     "ORDER BY r.numero_passage ASC";
        List<Reservation> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetFull(rs));
                }
            }
        }
        return list;
    }

    public void updateStatut(Long id, StatutReservation statut) throws SQLException {
        String sql = "UPDATE reservation SET statut = ?, date_modification = NOW() WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut.name());
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    public void updateNumeroAndHeure(Long id, int numero, Time heureRdv) throws SQLException {
        String sql = "UPDATE reservation SET numero_passage = ?, heure_rdv = ?, statut = 'ACCEPTEE', date_modification = NOW() WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, numero);
            ps.setTime(2, heureRdv);
            ps.setLong(3, id);
            ps.executeUpdate();
        }
    }

    public int countByDateAndStatut(LocalDate date, StatutReservation statut) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservation WHERE date_reservation = ? AND statut = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            ps.setString(2, statut.name());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public int countByDate(LocalDate date) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservation WHERE date_reservation = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private Reservation mapResultSetFull(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getLong("id"));
        r.setEtudiantId(rs.getLong("etudiant_id"));
        r.setDateReservation(rs.getDate("date_reservation").toLocalDate());
        Time hd = rs.getTime("heure_demande");
        if (hd != null) r.setHeureDemande(hd.toLocalTime());
        r.setNumeroPassage(rs.getObject("numero_passage") != null ? rs.getInt("numero_passage") : null);
        Time hr = rs.getTime("heure_rdv");
        if (hr != null) r.setHeureRdv(hr.toLocalTime());
        r.setStatut(StatutReservation.valueOf(rs.getString("statut")));
        Timestamp dc = rs.getTimestamp("date_creation");
        if (dc != null) r.setDateCreation(dc.toLocalDateTime());
        Timestamp dm = rs.getTimestamp("date_modification");
        if (dm != null) r.setDateModification(dm.toLocalDateTime());
        
        // Map etudiant
        Etudiant e = new Etudiant();
        e.setId(rs.getLong("etudiant_id"));
        e.setMatricule(rs.getString("matricule"));
        e.setClasse(rs.getString("classe"));
        e.setUtilisateurId(rs.getLong("utilisateur_id"));
        
        Utilisateur u = new Utilisateur();
        u.setId(rs.getLong("utilisateur_id"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setEmail(rs.getString("email"));
        e.setUtilisateur(u);
        
        r.setEtudiant(e);
        return r;
    }
}
