package com.distribudecodeur.controller;

// Import des classes nécessaires
import com.distribudecodeur.entity.Admin; // Entité Admin représentant un administrateur
import com.distribudecodeur.service.AdminService; // Service pour la logique métier Admin
import org.springframework.http.ResponseEntity; // Pour construire les réponses HTTP
import org.springframework.web.bind.annotation.*; // Pour les annotations REST

import java.util.HashMap; // Pour créer des maps clé-valeur
import java.util.List;     // Pour gérer des listes
import java.util.Map;      // Pour gérer des maps

// ===================== ANNOTATIONS DU CONTROLEUR =====================
// Indique que c'est un contrôleur REST (retourne JSON par défaut)
@RestController
// Route de base pour toutes les requêtes de ce contrôleur
@RequestMapping("/api/admins")
// Autorise les requêtes depuis n'importe quelle origine (CORS)
@CrossOrigin(origins = "http://localhost:5173")
public class AdminController {

    // Injection du service Admin pour gérer la logique métier
    private final AdminService adminService;

    // Constructeur pour initialiser le service
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // ===================== AJOUT D'UN ADMIN =====================
    // Méthode pour ajouter un nouvel admin via une requête POST
    @PostMapping
    public ResponseEntity<?> ajouterAdmin(@RequestBody Admin admin) {
        // Appel du service pour enregistrer l'admin
        Admin a = adminService.ajouterAdmin(admin);

        // Préparation de la réponse sous forme de map clé-valeur
        Map<String, Object> response = new HashMap<>();
        response.put("id", a.getId()); // ID généré
        response.put("nom", a.getNom()); // Nom de l'admin
        response.put("role", a.getRole().name()); // Role en string, utile pour le frontend

        // Retourne un HTTP 200 avec la map JSON
        return ResponseEntity.ok(response);
    }

    // ===================== LISTER TOUS LES ADMINS =====================
    // Méthode pour récupérer tous les admins via une requête GET
    @GetMapping
    public ResponseEntity<?> listeAdmins() {
        // Récupère tous les admins via le service
        List<Admin> admins = adminService.getAllAdmins();

        // Transforme chaque Admin en map JSON pour ne renvoyer que l'id, nom et role
        List<Map<String, Object>> result = admins.stream().map(a -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", a.getId());
            map.put("nom", a.getNom());
            map.put("role", a.getRole().name());
            return map;
        }).toList();

        // Retourne la liste au format JSON
        return ResponseEntity.ok(result);
    }
}