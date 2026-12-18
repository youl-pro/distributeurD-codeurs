package com.distribudecodeur.controller;

// Import des entités et services nécessaires
import com.distribudecodeur.entity.Decodeur; // Entité Décodeur
import com.distribudecodeur.entity.Notification; // Entité Notification
import com.distribudecodeur.service.DecodeurService; // Service Décodeur pour logique métier
import org.springframework.web.bind.annotation.*; // Pour annotations REST

import java.util.List; // Pour gérer des listes

// ===================== ANNOTATIONS DU CONTROLEUR =====================
// Indique que c'est un contrôleur REST (JSON par défaut)
@RestController
// Route de base pour toutes les requêtes concernant les décodeurs
@RequestMapping("/api/decodeurs")
// Autorise CORS uniquement pour l'origine du front React
@CrossOrigin(origins = "http://localhost:5173")
public class DecodeurController {

    // Injection du service Decodeur
    private final DecodeurService decodeurService;

    // Constructeur pour initialiser le service
    public DecodeurController(DecodeurService decodeurService) {
        this.decodeurService = decodeurService;
    }

    // ===================== LISTER TOUS LES DÉCODEURS =====================
    // Requête GET pour récupérer tous les décodeurs
    @GetMapping
    public List<Decodeur> getAllDecodeurs() {
        return decodeurService.getAllDecodeurs(); // Retourne la liste complète
    }

    // ===================== OBTENIR L'ÉTAT D'UN DÉCODEUR =====================
    // Requête GET pour vérifier si un décodeur est allumé ou éteint
    @GetMapping("/{id}/etat")
    public boolean obtenirEtat(@PathVariable Long id) {
        return decodeurService.obtenirEtat(id); // Retourne true = allumé, false = éteint
    }

    // ===================== REDÉMARRER UN DÉCODEUR =====================
    // Requête POST pour redémarrer un décodeur donné
    @PostMapping("/{id}/redemarrer")
    public List<Notification> redemarrerDecodeur(@PathVariable Long id) {
        return decodeurService.redemarrerDecodeur(id); // Retourne les notifications générées par le redémarrage
    }

    // ===================== AJOUTER UNE CHAÎNE À UN DÉCODEUR =====================
    // Requête POST pour ajouter une chaîne à un décodeur
    @PostMapping("/{id}/chaines")
    public Decodeur ajouterChaine(@PathVariable Long id, @RequestParam String chaine) {
        return decodeurService.ajouterChaine(id, chaine); // Retourne le décodeur mis à jour
    }

    // ===================== RETIRER UNE CHAÎNE D'UN DÉCODEUR =====================
    // Requête DELETE pour retirer une chaîne d’un décodeur
    @DeleteMapping("/{id}/chaines")
    public Decodeur retirerChaine(@PathVariable Long id, @RequestParam String chaine) {
        return decodeurService.retirerChaine(id, chaine); // Retourne le décodeur mis à jour
    }

    // ===================== TOGGLE ÉTAT D'UN DÉCODEUR =====================
    // Requête PUT pour changer l'état ON/OFF d’un décodeur
    @PutMapping("/{id}/toggle")
    public Decodeur toggle(@PathVariable Long id) {
        return decodeurService.toggleEtat(id); // Retourne le décodeur avec son nouvel état
    }

    // ===================== RETIRER UN DÉCODEUR D'UN CLIENT =====================
    // Requête DELETE pour retirer un décodeur spécifique d’un client
    @DeleteMapping("/clients/{clientId}/decodeurs/{decodeurId}")
    public Decodeur retirer(
            @PathVariable Long clientId,
            @PathVariable Long decodeurId
    ) {
        return decodeurService.retirerDecodeur(clientId, decodeurId); // Retourne le décodeur retiré
    }
}