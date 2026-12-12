package mr.iscae.infirmerie.service;

import mr.iscae.infirmerie.model.Consultation;
import mr.iscae.infirmerie.model.StatutReservation;
import mr.iscae.infirmerie.repository.ConsultationRepository;
import mr.iscae.infirmerie.repository.ReservationRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ConsultationService {
    private final ConsultationRepository consultationRepo;
    private final ReservationRepository reservationRepo;

    public ConsultationService() {
        this.consultationRepo = new ConsultationRepository();
        this.reservationRepo = new ReservationRepository();
    }

    public Consultation createConsultation(Long reservationId, String diagnostic, String ordonnance, 
                                           boolean attestation, String motifAttestation, 
                                           LocalDate dateExamenManque, Long infirmierId) throws SQLException {
        // Check if consultation already exists
        Consultation existing = consultationRepo.findByReservationId(reservationId);
        if (existing != null) {
            throw new SQLException("Consultation deja creee pour cette reservation");
        }
        
        Consultation c = new Consultation(reservationId);
        c.setDiagnostic(diagnostic);
        c.setOrdonnance(ordonnance);
        c.setAttestationExamen(attestation);
        c.setMotifAttestation(motifAttestation);
        c.setDateExamenManque(dateExamenManque);
        c.setInfirmierId(infirmierId);
        
        // Update reservation status to TERMINEE
        reservationRepo.updateStatut(reservationId, StatutReservation.TERMINEE);
        
        return consultationRepo.save(c);
    }

    public Consultation findById(Long id) throws SQLException {
        return consultationRepo.findById(id);
    }

    public Consultation findByReservationId(Long reservationId) throws SQLException {
        return consultationRepo.findByReservationId(reservationId);
    }

    public List<Consultation> findTodayConsultations() throws SQLException {
        return consultationRepo.findByDate(LocalDate.now());
    }

    public List<Consultation> findWithAttestation() throws SQLException {
        return consultationRepo.findWithAttestation();
    }

    public int countTodayConsultations() throws SQLException {
        return consultationRepo.countByDate(LocalDate.now());
    }

    public int countTodayAttestations() throws SQLException {
        return consultationRepo.countAttestationsByDate(LocalDate.now());
    }

    public int countTodayOrdonnances() throws SQLException {
        return consultationRepo.countOrdonnancesByDate(LocalDate.now());
    }
}
