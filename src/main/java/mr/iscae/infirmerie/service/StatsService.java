package mr.iscae.infirmerie.service;

import mr.iscae.infirmerie.repository.ConsultationRepository;
import mr.iscae.infirmerie.repository.ReservationRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class StatsService {
    private final ReservationRepository reservationRepo;
    private final ConsultationRepository consultationRepo;

    public StatsService() {
        this.reservationRepo = new ReservationRepository();
        this.consultationRepo = new ConsultationRepository();
    }

    public int getTodayReservations() throws SQLException {
        return reservationRepo.countByDate(LocalDate.now());
    }

    public int getTodayConsultations() throws SQLException {
        return consultationRepo.countByDate(LocalDate.now());
    }

    public int getTodayAttestations() throws SQLException {
        return consultationRepo.countAttestationsByDate(LocalDate.now());
    }

    public int getTodayOrdonnances() throws SQLException {
        return consultationRepo.countOrdonnancesByDate(LocalDate.now());
    }

    public Map<String, Integer> getMonthlyConsultations() throws SQLException {
        Map<String, Integer> data = new LinkedHashMap<>();
        LocalDate now = LocalDate.now();
        int year = now.getYear();
        
        String[] months = {"Jan", "Fev", "Mar", "Avr", "Mai", "Jun", "Jul", "Aou", "Sep", "Oct", "Nov", "Dec"};
        
        for (int i = 1; i <= 12; i++) {
            int count = consultationRepo.countByMonth(year, i);
            data.put(months[i - 1], count);
        }
        
        return data;
    }
}
