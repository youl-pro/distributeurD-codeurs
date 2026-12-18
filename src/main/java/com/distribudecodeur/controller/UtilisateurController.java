package com.distribudecodeur.controller;

// Import des DTO, entités et services nécessaires
import com.distribudecodeur.dto.LoginRequest; // Objet pour la requête login (nom + mot de passe)
import com.distribudecodeur.entity.Client; // Entité Client
import com.distribudecodeur.entity.Utilisateur; // Entité générique Utilisateur
import com.distribudecodeur.service.UtilisateurService; // Service pour gérer les utilisateurs
import org.springframework.http.ResponseEntity; // Pour construire les réponses HTTP
import org.springframework.web.bind.annotation.*; // Annotations REST
import java.util.HashMap;
import java.util.Map;

// ===================== ANNOTATIONS DU CONTROLEUR =====================
// Indique que c'est un contrôleur REST (JSON par défaut)
@RestController
// Route de base pour toutes les requêtes d’authentification
@RequestMapping("/auth")
// Autorise toutes les origines pour le front-end (React)
@CrossOrigin(origins ="http://localhost:5173")
public class UtilisateurController {

    // Injection du service Utilisateur
    private final UtilisateurService utilisateurService;

    // Constructeur pour initialiser le service
    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    // ===================== LOGIN =====================
    // Requête POST pour authentifier un utilisateur
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            // Vérification des identifiants via le service
            Utilisateur user = utilisateurService.login(
                    request.getNom(),
                    request.getMotDePasse()
            );

            // Création de la réponse JSON
            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId());
            response.put("nom", user.getNom());
            response.put("role", user.getRole().name());

            // 🔹 Si l'utilisateur est un client, ajouter la liste des décodeurs
            if (user.getRole() != null && user.getRole().name().equals("CLIENT") && user instanceof Client client) {
                response.put("decodeurs", client.getDecodeurs());
            }

            // Retourner la réponse avec statut 200 OK
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            // Gestion des erreurs : identifiants invalides ou utilisateur non trouvé
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            // Retourner la réponse avec statut 400 Bad Request
            return ResponseEntity.badRequest().body(error);
        }
    }
}