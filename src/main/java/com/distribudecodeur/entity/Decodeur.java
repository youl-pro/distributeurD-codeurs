package com.distribudecodeur.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

// Entité JPA représentant un décodeur
@Entity
@Table(name = "decodeurs")
public class Decodeur {

    // ===== Attributs =====

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // clé primaire auto-incrémentée
    private Long id;

    @Column(nullable = false) // type du décodeur obligatoire
    private String type;

    @Column(nullable = false) // état allumé/éteint obligatoire
    private boolean etat;

    @ElementCollection // collection simple de chaînes, persistée dans une table séparée
    private List<String> chaines = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "client_id", nullable = true) // clé étrangère vers Client
    @JsonBackReference ("decodeurs") // évite boucle infinie lors de la sérialisation JSON
    private Client client;

    // ===== Constructeurs =====

    public Decodeur() { } // constructeur vide obligatoire pour JPA

    public Decodeur(Long id, String type, boolean etat, List<String> chaines, Client client) {
        this.id = id;
        this.type = type;
        this.etat = etat;
        this.chaines = chaines;
        this.client = client;
    }

    // ===== Getters / Setters =====

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public boolean isEtat() { return etat; }
    public void setEtat(boolean etat) { this.etat = etat; }

    public List<String> getChaines() { return chaines; }
    public void setChaines(List<String> chaines) { this.chaines = chaines; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    // ===== Méthodes métier =====

    // Allumer/redémarrer le décodeur
    public String redemarrer() {
        this.etat = true;
        return "Décodeur redémarré";
    }

    // Éteindre le décodeur
    public String eteindre() {
        this.etat = false;
        return "Décodeur éteint";
    }

    // Réinitialiser le décodeur (supprime toutes les chaînes)
    public String reinitialiser() {
        this.chaines.clear();
        return "Décodeur réinitialisé : aucune chaîne";
    }

    // Ajouter une chaîne si elle n'existe pas déjà
    public void ajouterChaine(String chaine) {
        if (chaine != null && !chaines.contains(chaine)) {
            chaines.add(chaine);
        }
    }

    // Retirer une chaîne
    public void retirerChaine(String chaine) {
        chaines.remove(chaine);
    }
}