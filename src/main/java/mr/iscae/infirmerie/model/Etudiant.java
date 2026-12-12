package mr.iscae.infirmerie.model;

import java.time.LocalDate;

public class Etudiant {
    private Long id;
    private Long utilisateurId;
    private String matricule;
    private String classe;
    private LocalDate dateNaissance;
    private String telephone;
    
    // Reference to Utilisateur for convenience
    private Utilisateur utilisateur;

    public Etudiant() {}

    public Etudiant(Long utilisateurId, String matricule, String classe) {
        this.utilisateurId = utilisateurId;
        this.matricule = matricule;
        this.classe = classe;
    }

    // Getters
    public Long getId() { return id; }
    public Long getUtilisateurId() { return utilisateurId; }
    public String getMatricule() { return matricule; }
    public String getClasse() { return classe; }
    public LocalDate getDateNaissance() { return dateNaissance; }
    public String getTelephone() { return telephone; }
    public Utilisateur getUtilisateur() { return utilisateur; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setUtilisateurId(Long utilisateurId) { this.utilisateurId = utilisateurId; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public void setClasse(String classe) { this.classe = classe; }
    public void setDateNaissance(LocalDate dateNaissance) { this.dateNaissance = dateNaissance; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }

    @Override
    public String toString() {
        return "Etudiant{id=" + id + ", matricule='" + matricule + "', classe='" + classe + "'}";
    }
}
