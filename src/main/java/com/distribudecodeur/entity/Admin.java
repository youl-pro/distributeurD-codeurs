package com.distribudecodeur.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

// Entité JPA représentant un administrateur
@Entity
@Table(name = "admins")
public class Admin extends Utilisateur {

    // ===== Constructeurs =====
    // JPA a besoin d’un constructeur sans arguments pour créer des instances via réflexion
    public Admin() {
        super(); // Appelle le constructeur par défaut de la classe parent (Utilisateur)
        this.setRole(Role.ADMIN); // Définit explicitement le rôle à ADMIN
    }

    // Constructeur avec id, nom et mot de passe
    // Utile pour créer un objet Admin existant ou pour tests
    public Admin(Long id, String nom, String motDePasse) {
        super(id, nom, motDePasse, Role.ADMIN); // Appelle le constructeur parent avec le rôle ADMIN
    }

    // Constructeur sans id
    // Utile lors de la création d’un nouvel admin avant qu’il ne soit persisté en base
    public Admin(String nom, String motDePasse) {
        super(null, nom, motDePasse, Role.ADMIN); // id = null avant persistance
    }
}