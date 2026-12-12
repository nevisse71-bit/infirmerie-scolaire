package mr.iscae.infirmerie.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Consultation {
    private Long id;
    private Long reservationId;
    private String diagnostic;
    private String ordonnance;
    private boolean attestationExamen;
    private String motifAttestation;
    private LocalDate dateExamenManque;
    private LocalDateTime dateConsultation;
    private Long infirmierId;
    
    // References for convenience
    private Reservation reservation;
    private Utilisateur infirmier;

    public Consultation() {
        this.dateConsultation = LocalDateTime.now();
        this.attestationExamen = false;
    }

    public Consultation(Long reservationId) {
        this();
        this.reservationId = reservationId;
    }

    // Getters
    public Long getId() { return id; }
    public Long getReservationId() { return reservationId; }
    public String getDiagnostic() { return diagnostic; }
    public String getOrdonnance() { return ordonnance; }
    public boolean isAttestationExamen() { return attestationExamen; }
    public String getMotifAttestation() { return motifAttestation; }
    public LocalDate getDateExamenManque() { return dateExamenManque; }
    public LocalDateTime getDateConsultation() { return dateConsultation; }
    public Long getInfirmierId() { return infirmierId; }
    public Reservation getReservation() { return reservation; }
    public Utilisateur getInfirmier() { return infirmier; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }
    public void setDiagnostic(String diagnostic) { this.diagnostic = diagnostic; }
    public void setOrdonnance(String ordonnance) { this.ordonnance = ordonnance; }
    public void setAttestationExamen(boolean attestationExamen) { this.attestationExamen = attestationExamen; }
    public void setMotifAttestation(String motifAttestation) { this.motifAttestation = motifAttestation; }
    public void setDateExamenManque(LocalDate dateExamenManque) { this.dateExamenManque = dateExamenManque; }
    public void setDateConsultation(LocalDateTime dateConsultation) { this.dateConsultation = dateConsultation; }
    public void setInfirmierId(Long infirmierId) { this.infirmierId = infirmierId; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }
    public void setInfirmier(Utilisateur infirmier) { this.infirmier = infirmier; }

    @Override
    public String toString() {
        return "Consultation{id=" + id + ", reservationId=" + reservationId + ", attestation=" + attestationExamen + "}";
    }
}
