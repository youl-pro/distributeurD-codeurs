package com.distribudecodeur.repository;

import com.distribudecodeur.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// Repository pour Admin : interface qui permet d'accéder à la table "admins" via JPA
public interface AdminRepository extends JpaRepository<Admin, Long> {

    // Méthode pour trouver un admin par son nom
    // Retourne un Optional<Admin> pour gérer le cas où aucun admin n'est trouvé
    // Utile notamment pour l'authentification
    Optional<Admin> findByNom(String nom);
}