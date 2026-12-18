package com.distribudecodeur.repository;

import com.distribudecodeur.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// Repository pour Utilisateur : permet d'accéder à tous les utilisateurs (Admin et Client)
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    // Méthode pour trouver un utilisateur par son nom
    // Utile pour l'authentification générale (client ou admin)
    Optional<Utilisateur> findByNom(String nom);
}