package com.distribudecodeur.repository;

import com.distribudecodeur.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// Repository pour Client : interface qui permet d'accéder à la table "clients" via JPA
public interface ClientRepository extends JpaRepository<Client, Long> {

    // Méthode pour trouver un client par son nom
    // Retourne un Optional<Client> pour gérer le cas où aucun client n'est trouvé
    // Utile pour l'authentification
    Optional<Client> findByNom(String nom);
}