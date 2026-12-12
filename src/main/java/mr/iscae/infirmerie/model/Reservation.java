package mr.iscae.infirmerie.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

public class Reservation {
    private Long id;
    private Long etudiantId;
    private LocalDate dateReservation;
    private LocalTime heureDemande;
    private Integer numeroPassage;
    private LocalTime heureRdv;
    private StatutReservation statut;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
    
    // Reference for convenience
    private Etudiant etudiant;

    public Reservation() {
        this.statut = StatutReservation.EN_ATTENTE;
        this.dateCreation = LocalDateTime.now();
        this.dateReservation = LocalDate.now();
        this.heureDemande = LocalTime.now();
    }

    public Reservation(Long etudiantId) {
        this();
        this.etudiantId = etudiantId;
    }

    // Getters
    public Long getId() { return id; }
    public Long getEtudiantId() { return etudiantId; }
    public LocalDate getDateReservation() { return dateReservation; }
    public LocalTime getHeureDemande() { return heureDemande; }
    public Integer getNumeroPassage() { return numeroPassage; }
    public LocalTime getHeureRdv() { return heureRdv; }
    public StatutReservation getStatut() { return statut; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public LocalDateTime getDateModification() { return dateModification; }
    public Etudiant getEtudiant() { return etudiant; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setEtudiantId(Long etudiantId) { this.etudiantId = etudiantId; }
    public void setDateReservation(LocalDate dateReservation) { this.dateReservation = dateReservation; }
    public void setHeureDemande(LocalTime heureDemande) { this.heureDemande = heureDemande; }
    public void setNumeroPassage(Integer numeroPassage) { this.numeroPassage = numeroPassage; }
    public void setHeureRdv(LocalTime heureRdv) { this.heureRdv = heureRdv; }
    public void setStatut(StatutReservation statut) { this.statut = statut; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public void setDateModification(LocalDateTime dateModification) { this.dateModification = dateModification; }
    public void setEtudiant(Etudiant etudiant) { this.etudiant = etudiant; }

    @Override
    public String toString() {
        return "Reservation{id=" + id + ", etudiantId=" + etudiantId + ", date=" + dateReservation + ", statut=" + statut + "}";
    }
}
