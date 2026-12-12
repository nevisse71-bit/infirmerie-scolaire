package mr.iscae.infirmerie.model;

import java.time.LocalDateTime;

public class Utilisateur {
    private Long id;
    private String email;
    private String motDePasse;
    private String nom;
    private String prenom;
    private Role role;
    private LocalDateTime dateCreation;
    private boolean actif;

    public Utilisateur() {
        this.actif = true;
        this.dateCreation = LocalDateTime.now();
    }

    public Utilisateur(String email, String motDePasse, String nom, String prenom, Role role) {
        this();
        this.email = email;
        this.motDePasse = motDePasse;
        this.nom = nom;
        this.prenom = prenom;
        this.role = role;
    }

    // Getters
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getMotDePasse() { return motDePasse; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public Role getRole() { return role; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public boolean isActif() { return actif; }
    public String getNomComplet() { return prenom + " " + nom; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setEmail(String email) { this.email = email; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public void setNom(String nom) { this.nom = nom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public void setRole(Role role) { this.role = role; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public void setActif(boolean actif) { this.actif = actif; }

    @Override
    public String toString() {
        return "Utilisateur{id=" + id + ", email='" + email + "', nom='" + nom + "', prenom='" + prenom + "', role=" + role + "}";
    }
}
