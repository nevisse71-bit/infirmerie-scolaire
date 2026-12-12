package mr.iscae.infirmerie.repository;

import mr.iscae.infirmerie.model.*;
import mr.iscae.infirmerie.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ConsultationRepository {

    public Consultation save(Consultation c) throws SQLException {
        String sql = "INSERT INTO consultation (reservation_id, diagnostic, ordonnance, attestation_examen, motif_attestation, date_examen_manque, infirmier_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, c.getReservationId());
            ps.setString(2, c.getDiagnostic());
            ps.setString(3, c.getOrdonnance());
            ps.setBoolean(4, c.isAttestationExamen());
            ps.setString(5, c.getMotifAttestation());
            ps.setDate(6, c.getDateExamenManque() != null ? Date.valueOf(c.getDateExamenManque()) : null);
            ps.setLong(7, c.getInfirmierId());
            ps.executeUpdate();
            
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    c.setId(keys.getLong(1));
                }
            }
        }
        return c;
    }

    public Consultation findById(Long id) throws SQLException {
        String sql = "SELECT c.*, r.etudiant_id, r.date_reservation, r.numero_passage, r.statut as r_statut, " +
                     "e.matricule, e.classe, u.nom, u.prenom, u.email " +
                     "FROM consultation c " +
                     "JOIN reservation r ON c.reservation_id = r.id " +
                     "JOIN etudiant e ON r.etudiant_id = e.id " +
                     "JOIN utilisateur u ON e.utilisateur_id = u.id " +
                     "WHERE c.id = ?";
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

    public Consultation findByReservationId(Long reservationId) throws SQLException {
        String sql = "SELECT c.*, r.etudiant_id, r.date_reservation, r.numero_passage, r.statut as r_statut, " +
                     "e.matricule, e.classe, u.nom, u.prenom, u.email " +
                     "FROM consultation c " +
                     "JOIN reservation r ON c.reservation_id = r.id " +
                     "JOIN etudiant e ON r.etudiant_id = e.id " +
                     "JOIN utilisateur u ON e.utilisateur_id = u.id " +
                     "WHERE c.reservation_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, reservationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetFull(rs);
                }
            }
        }
        return null;
    }

    public List<Consultation> findByDate(LocalDate date) throws SQLException {
        String sql = "SELECT c.*, r.etudiant_id, r.date_reservation, r.numero_passage, r.statut as r_statut, " +
                     "e.matricule, e.classe, u.nom, u.prenom, u.email " +
                     "FROM consultation c " +
                     "JOIN reservation r ON c.reservation_id = r.id " +
                     "JOIN etudiant e ON r.etudiant_id = e.id " +
                     "JOIN utilisateur u ON e.utilisateur_id = u.id " +
                     "WHERE DATE(c.date_consultation) = ? " +
                     "ORDER BY c.date_consultation DESC";
        List<Consultation> list = new ArrayList<>();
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

    public List<Consultation> findWithAttestation() throws SQLException {
        String sql = "SELECT c.*, r.etudiant_id, r.date_reservation, r.numero_passage, r.statut as r_statut, " +
                     "e.matricule, e.classe, u.nom, u.prenom, u.email " +
                     "FROM consultation c " +
                     "JOIN reservation r ON c.reservation_id = r.id " +
                     "JOIN etudiant e ON r.etudiant_id = e.id " +
                     "JOIN utilisateur u ON e.utilisateur_id = u.id " +
                     "WHERE c.attestation_examen = TRUE " +
                     "ORDER BY c.date_consultation DESC";
        List<Consultation> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetFull(rs));
                }
            }
        }
        return list;
    }

    public int countByDate(LocalDate date) throws SQLException {
        String sql = "SELECT COUNT(*) FROM consultation WHERE DATE(date_consultation) = ?";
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

    public int countAttestationsByDate(LocalDate date) throws SQLException {
        String sql = "SELECT COUNT(*) FROM consultation WHERE DATE(date_consultation) = ? AND attestation_examen = TRUE";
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

    public int countOrdonnancesByDate(LocalDate date) throws SQLException {
        String sql = "SELECT COUNT(*) FROM consultation WHERE DATE(date_consultation) = ? AND ordonnance IS NOT NULL AND ordonnance != ''";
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

    public int countByMonth(int year, int month) throws SQLException {
        String sql = "SELECT COUNT(*) FROM consultation WHERE YEAR(date_consultation) = ? AND MONTH(date_consultation) = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, year);
            ps.setInt(2, month);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private Consultation mapResultSetFull(ResultSet rs) throws SQLException {
        Consultation c = new Consultation();
        c.setId(rs.getLong("id"));
        c.setReservationId(rs.getLong("reservation_id"));
        c.setDiagnostic(rs.getString("diagnostic"));
        c.setOrdonnance(rs.getString("ordonnance"));
        c.setAttestationExamen(rs.getBoolean("attestation_examen"));
        c.setMotifAttestation(rs.getString("motif_attestation"));
        Date dem = rs.getDate("date_examen_manque");
        if (dem != null) c.setDateExamenManque(dem.toLocalDate());
        Timestamp dc = rs.getTimestamp("date_consultation");
        if (dc != null) c.setDateConsultation(dc.toLocalDateTime());
        c.setInfirmierId(rs.getLong("infirmier_id"));
        
        // Map reservation
        Reservation r = new Reservation();
        r.setId(rs.getLong("reservation_id"));
        r.setEtudiantId(rs.getLong("etudiant_id"));
        r.setDateReservation(rs.getDate("date_reservation").toLocalDate());
        r.setNumeroPassage(rs.getObject("numero_passage") != null ? rs.getInt("numero_passage") : null);
        r.setStatut(StatutReservation.valueOf(rs.getString("r_statut")));
        
        // Map etudiant
        Etudiant e = new Etudiant();
        e.setId(rs.getLong("etudiant_id"));
        e.setMatricule(rs.getString("matricule"));
        e.setClasse(rs.getString("classe"));
        
        Utilisateur u = new Utilisateur();
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setEmail(rs.getString("email"));
        e.setUtilisateur(u);
        
        r.setEtudiant(e);
        c.setReservation(r);
        
        return c;
    }
}
