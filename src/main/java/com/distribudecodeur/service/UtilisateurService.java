package com.distribudecodeur.service;

import com.distribudecodeur.entity.Utilisateur;
import com.distribudecodeur.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;

    public UtilisateurService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    /**
     * Authentifie un utilisateur par son nom et mot de passe.
     * @param nom le nom de l'utilisateur
     * @param motDePasse le mot de passe en clair
     * @return l'utilisateur si login OK
     */
    public Utilisateur login(String nom, String motDePasse) {
        // Cherche l'utilisateur par nom
        Utilisateur user = utilisateurRepository.findByNom(nom)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Vérifie le mot de passe
        if (!user.getMotDePasse().equals(motDePasse)) {
            throw new RuntimeException("Mot de passe incorrect");
        }

        // Retourne l'utilisateur avec son rôle
        return user;
    }

    /**
     * Ajouter un nouvel utilisateur (Admin ou Client)
     */
    public Utilisateur ajouterUtilisateur(Utilisateur utilisateur) {
        return utilisateurRepository.save(utilisateur);
    }



}