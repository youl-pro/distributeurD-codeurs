package com.distribudecodeur.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

// Entité JPA représentant un client
@Entity
@Table(name = "clients")
public class Client extends Utilisateur {

    // Relation OneToMany avec Decodeur
    // mappedBy = "client" indique que la clé étrangère est gérée par Decodeur
    // cascade ALL = toutes les opérations (persist, merge, remove, etc.) se propagent aux décodeurs
    // orphanRemoval = true supprime automatiquement les décodeurs détachés de ce client
    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("decodeurs") // Gère la sérialisation JSON pour éviter les boucles infinies
    private List<Decodeur> decodeurs = new ArrayList<>();

    // ===== Constructeurs =====

    // Constructeur vide obligatoire pour JPA
    public Client() {
        super(null, null, null, Role.CLIENT); // id, nom, motDePasse = null, rôle = CLIENT
    }

    // Constructeur avec paramètres pour créer un client avec ses décodeurs
    public Client(Long id, String nom, String motDePasse, List<Decodeur> decodeurs) {
        super(id, nom, motDePasse, Role.CLIENT); // transmet id, nom et motDePasse au parent
        this.decodeurs = decodeurs != null ? decodeurs : new ArrayList<>();
    }

    // Constructeur pratique sans liste de décodeurs
    public Client(Long id, String nom, String motDePasse) {
        super(id, nom, motDePasse, Role.CLIENT);
    }

    public Client(String nom, String motDePasse) {
        super(null, nom, motDePasse, Role.CLIENT);
    }

    // ===== Getters et Setters =====
    public List<Decodeur> getDecodeurs() { return decodeurs; }
    public void setDecodeurs(List<Decodeur> decodeurs) { this.decodeurs = decodeurs; }

    // ===== Méthodes utilitaires =====

    // Méthode pour retirer un décodeur du client
    public void retirerDecodeur(Decodeur decodeur) {
        if (decodeur != null && decodeurs.contains(decodeur)) {
            decodeurs.remove(decodeur); // supprime de la liste
            decodeur.setClient(null);   // dissocie le client du décodeur
        }
    }
}