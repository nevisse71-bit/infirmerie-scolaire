package mr.iscae.infirmerie.service;

import mr.iscae.infirmerie.model.Etudiant;
import mr.iscae.infirmerie.repository.EtudiantRepository;

import java.sql.SQLException;

public class EtudiantService {
    private final EtudiantRepository etudiantRepo;

    public EtudiantService() {
        this.etudiantRepo = new EtudiantRepository();
    }

    public Etudiant findById(Long id) throws SQLException {
        return etudiantRepo.findById(id);
    }

    public Etudiant findByUtilisateurId(Long utilisateurId) throws SQLException {
        return etudiantRepo.findByUtilisateurId(utilisateurId);
    }

    public Etudiant findByMatricule(String matricule) throws SQLException {
        return etudiantRepo.findByMatricule(matricule);
    }
}
