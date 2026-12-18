package com.distribudecodeur.repository;

import com.distribudecodeur.entity.Decodeur;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// Repository pour Decodeur : interface qui permet d'accéder à la table "decodeurs" via JPA
public interface DecodeurRepository extends JpaRepository<Decodeur, Long> {

    // Méthode pour récupérer tous les décodeurs appartenant à un client donné
    // Reçoit l'id du client et retourne une liste de Decodeur
    List<Decodeur> findByClientId(Long clientId);
}