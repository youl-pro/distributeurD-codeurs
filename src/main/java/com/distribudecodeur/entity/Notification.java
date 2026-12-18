package com.distribudecodeur.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonBackReference;

// Entité JPA représentant une notification envoyée à un utilisateur
@Entity
@Table(name = "notifications")
public class Notification {

    // ===== Attributs =====

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // clé primaire auto-incrémentée
    private Long id;

    @Column(nullable = false) // message obligatoire
    private String message;

    @Column(nullable = false) // date d'envoi obligatoire
    private LocalDateTime dateEnvoi;

    // Type du décodeur concerné (ex. HD / SD)
    private String decodeurType;

    @ManyToOne(fetch = FetchType.LAZY) // relation vers l'utilisateur propriétaire
    @JoinColumn(name = "utilisateur_id", nullable = false) // clé étrangère obligatoire
    @JsonBackReference ("notifications") // évite la boucle infinie lors de la sérialisation JSON
    private Utilisateur utilisateur;

    // ===== Constructeurs =====

    public Notification() {} // constructeur vide obligatoire pour JPA

    public Notification(Long id, String message, LocalDateTime dateEnvoi, String decodeurType, Utilisateur utilisateur) {
        this.id = id;
        this.message = message;
        this.dateEnvoi = dateEnvoi;
        this.decodeurType = decodeurType;
        this.utilisateur = utilisateur;
    }

    // ===== Hooks JPA =====

    // Avant d'insérer la notification, définir automatiquement la date d'envoi
    @PrePersist
    public void prePersist() {
        this.dateEnvoi = LocalDateTime.now();
    }

    // ===== Getters & Setters =====

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getDateEnvoi() { return dateEnvoi; }
    public void setDateEnvoi(LocalDateTime dateEnvoi) { this.dateEnvoi = dateEnvoi; }

    public String getDecodeurType() { return decodeurType; }
    public void setDecodeurType(String decodeurType) { this.decodeurType = decodeurType; }

    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }
}