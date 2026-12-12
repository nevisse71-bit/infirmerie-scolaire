package mr.iscae.infirmerie.service;

import mr.iscae.infirmerie.model.Reservation;
import mr.iscae.infirmerie.model.StatutReservation;
import mr.iscae.infirmerie.repository.ReservationRepository;

import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class ReservationService {
    private final ReservationRepository reservationRepo;

    public ReservationService() {
        this.reservationRepo = new ReservationRepository();
    }

    public Reservation createReservation(Long etudiantId) throws SQLException {
        // Check if student already has a reservation today
        LocalDate today = LocalDate.now();
        Reservation existing = reservationRepo.findByEtudiantIdAndDate(etudiantId, today);
        if (existing != null) {
            throw new SQLException("Vous avez deja une reservation pour aujourd'hui");
        }
        
        Reservation r = new Reservation(etudiantId);
        return reservationRepo.save(r);
    }

    public Reservation findById(Long id) throws SQLException {
        return reservationRepo.findById(id);
    }

    public List<Reservation> findByEtudiantId(Long etudiantId) throws SQLException {
        return reservationRepo.findByEtudiantId(etudiantId);
    }

    public List<Reservation> findTodayReservations() throws SQLException {
        return reservationRepo.findByDate(LocalDate.now());
    }

    public List<Reservation> findTodayPending() throws SQLException {
        return reservationRepo.findByDateAndStatut(LocalDate.now(), StatutReservation.EN_ATTENTE);
    }

    public List<Reservation> findTodayApproved() throws SQLException {
        return reservationRepo.findApprovedByDate(LocalDate.now());
    }

    public List<Reservation> findTodayAccepted() throws SQLException {
        return reservationRepo.findByDateAndStatut(LocalDate.now(), StatutReservation.ACCEPTEE);
    }

    public void approveReservation(Long id, int numero, LocalTime heureRdv) throws SQLException {
        reservationRepo.updateNumeroAndHeure(id, numero, Time.valueOf(heureRdv));
    }

    public void updateStatut(Long id, StatutReservation statut) throws SQLException {
        reservationRepo.updateStatut(id, statut);
    }

    public void refuseReservation(Long id) throws SQLException {
        reservationRepo.updateStatut(id, StatutReservation.REFUSEE);
    }

    public void startConsultation(Long id) throws SQLException {
        reservationRepo.updateStatut(id, StatutReservation.EN_COURS);
    }

    public void finishConsultation(Long id) throws SQLException {
        reservationRepo.updateStatut(id, StatutReservation.TERMINEE);
    }

    public int countTodayReservations() throws SQLException {
        return reservationRepo.countByDate(LocalDate.now());
    }

    public int countTodayCompleted() throws SQLException {
        return reservationRepo.countByDateAndStatut(LocalDate.now(), StatutReservation.TERMINEE);
    }
}
