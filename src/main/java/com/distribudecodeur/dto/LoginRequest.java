package com.distribudecodeur.dto;

// DTO pour encapsuler les informations envoyées lors du login
public class LoginRequest {

    // Nom de l'utilisateur (champ envoyé depuis le front-end)
    private String nom;

    // Mot de passe de l'utilisateur (champ envoyé depuis le front-end)
    private String motDePasse;

    // ===================== GETTERS ET SETTERS =====================
    // Récupérer le nom de l'utilisateur
    public String getNom() { return nom; }

    // Définir le nom de l'utilisateur
    public void setNom(String nom) { this.nom = nom; }

    // Récupérer le mot de passe
    public String getMotDePasse() { return motDePasse; }

    // Définir le mot de passe
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
}