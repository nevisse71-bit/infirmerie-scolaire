package mr.iscae.infirmerie.service;

import mr.iscae.infirmerie.model.Etudiant;
import mr.iscae.infirmerie.model.Role;
import mr.iscae.infirmerie.model.Utilisateur;
import mr.iscae.infirmerie.repository.EtudiantRepository;
import mr.iscae.infirmerie.repository.UtilisateurRepository;
import mr.iscae.infirmerie.util.PasswordUtil;

import java.sql.SQLException;

public class AuthService {
    private final UtilisateurRepository utilisateurRepo;
    private final EtudiantRepository etudiantRepo;

    public AuthService() {
        this.utilisateurRepo = new UtilisateurRepository();
        this.etudiantRepo = new EtudiantRepository();
    }

    public Utilisateur authenticate(String email, String password) throws SQLException {
        Utilisateur user = utilisateurRepo.findByEmail(email);
        if (user != null && user.isActif()) {
            String hashedInput = PasswordUtil.hashPassword(password);
            if (hashedInput.equals(user.getMotDePasse())) {
                return user;
            }
        }
        return null;
    }

    public Utilisateur register(String email, String password, String nom, String prenom, 
                                 String matricule, String classe) throws SQLException {
        // Check if email already exists
        if (utilisateurRepo.findByEmail(email) != null) {
            throw new SQLException("Email deja utilise");
        }
        
        // Check if matricule already exists
        if (etudiantRepo.findByMatricule(matricule) != null) {
            throw new SQLException("Matricule deja utilise");
        }
        
        // Create user with hashed password
        String hashedPassword = PasswordUtil.hashPassword(password);
        Utilisateur user = new Utilisateur(email, hashedPassword, nom, prenom, Role.ETUDIANT);
        user = utilisateurRepo.save(user);
        
        // Create student record
        Etudiant etudiant = new Etudiant(user.getId(), matricule, classe);
        etudiantRepo.save(etudiant);
        
        return user;
    }

    public Utilisateur findById(Long id) throws SQLException {
        return utilisateurRepo.findById(id);
    }

    public Etudiant findEtudiantByUtilisateurId(Long utilisateurId) throws SQLException {
        return etudiantRepo.findByUtilisateurId(utilisateurId);
    }
}
