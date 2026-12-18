package com.distribudecodeur.controller;

// Import des entités et services nécessaires
import com.distribudecodeur.entity.Notification; // Entité Notification
import com.distribudecodeur.service.NotificationService; // Service Notification
import org.springframework.web.bind.annotation.*; // Annotations REST
import java.util.List; // Pour manipuler des listes

// ===================== ANNOTATIONS DU CONTROLEUR =====================
// Indique que c'est un contrôleur REST (JSON par défaut)
@RestController
// Route de base pour toutes les requêtes concernant les notifications
@RequestMapping("/api/notifications")
// Autorise CORS uniquement pour l'origine du front React
@CrossOrigin(origins = "http://localhost:5173")
public class NotificationController {

    // Injection du service Notification
    private final NotificationService notificationService;

    // Constructeur pour initialiser le service
    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // ===================== AJOUTER UNE NOTIFICATION =====================
    // Requête POST pour créer une nouvelle notification
    @PostMapping
    public Notification ajouterNotification(@RequestBody Notification notification) {
        return notificationService.ajouterNotification(notification); // Retourne la notification créée
    }

    // ===================== LISTER TOUTES LES NOTIFICATIONS =====================
    // Requête GET pour récupérer toutes les notifications
    @GetMapping
    public List<Notification> listeNotifications() {
        return notificationService.getAllNotifications(); // Retourne la liste complète
    }

    // ===================== LISTER LES NOTIFICATIONS D’UN CLIENT =====================
    // Requête GET pour récupérer les notifications d’un client spécifique
    @GetMapping("/client/{id}")
    public List<Notification> getNotificationsByClient(@PathVariable Long id) {
        return notificationService.listeNotificationsDunUtilisateur(
                notificationService.findById(id) // Récupère le client par ID avant de lister ses notifications
        );
    }
}