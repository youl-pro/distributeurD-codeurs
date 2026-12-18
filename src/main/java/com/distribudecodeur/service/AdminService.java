package com.distribudecodeur.service;

import com.distribudecodeur.entity.Admin;
import com.distribudecodeur.repository.AdminRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service // Annotation Spring pour déclarer que c'est un service
public class AdminService {

    private final AdminRepository adminRepository;

    public AdminService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository; // Injection du repository
    }

    // ===== Méthodes métier =====

    // Ajouter un administrateur dans la base de données
    public Admin ajouterAdmin(Admin admin) {
        return adminRepository.save(admin);
    }

    // Modifier un administrateur existant par son id
    public Admin modifierAdmin(Long id, Admin adminDetails) {
        Optional<Admin> adminOpt = adminRepository.findById(id); // Recherche par id
        if(adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            admin.setNom(adminDetails.getNom()); // Met à jour le nom
            admin.setMotDePasse(adminDetails.getMotDePasse()); // Met à jour le mot de passe
            return adminRepository.save(admin); // Sauvegarde les modifications
        }
        throw new RuntimeException("Admin non trouvé avec l'id : " + id); // Gestion d'erreur si non trouvé
    }

    // Rechercher un admin par son nom (utile pour l’authentification)
    public Optional<Admin> getAdminByNom(String nom) {
        return adminRepository.findByNom(nom);
    }

    // Récupérer la liste de tous les administrateurs
    public List<Admin> getAllAdmins(){
        return adminRepository.findAll();
    }
}