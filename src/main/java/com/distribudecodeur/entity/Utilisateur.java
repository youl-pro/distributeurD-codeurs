package com.distribudecodeur.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "utilisateurs")
// Héritage JOINED pour que chaque sous-classe (Client, Admin) ait sa propre table reliée à cette table
@Inheritance(strategy = InheritanceType.JOINED)
public class Utilisateur {

    // ===== Attributs =====

    // Clé primaire auto-générée
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Rôle obligatoire : ADMIN ou CLIENT
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // Nom de l'utilisateur (obligatoire)
    @Column(nullable = false)
    private String nom;

    // Mot de passe de l'utilisateur (écriture seulement côté JSON pour sécurité)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false)
    private String motDePasse;

    // Liste des notifications associées à cet utilisateur
    @JsonManagedReference("notifications")
    @OneToMany(mappedBy = "utilisateur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Notification> notifications;

    // ===== Constructeurs =====

    // Constructeur vide requis par JPA pour instancier des objets via réflexion
    public Utilisateur() {}

    // Constructeur complet incluant id, nom, mot de passe et rôle
    public Utilisateur(Long id, String nom, String motDePasse, Role role) {
        this.id = id;
        this.nom = nom;
        this.motDePasse = motDePasse;
        this.role = role;
    }

    // ===== Getters et Setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public List<Notification> getNotifications() { return notifications; }
    public void setNotifications(List<Notification> notifications) { this.notifications = notifications; }
}