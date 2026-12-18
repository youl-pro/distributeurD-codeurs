package com.distribudecodeur.service;

import com.distribudecodeur.entity.Client;
import com.distribudecodeur.entity.Notification;
import com.distribudecodeur.entity.Utilisateur;
import com.distribudecodeur.repository.NotificationRepository;
import com.distribudecodeur.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

// Logique métier pour gérer les notifications des utilisateurs
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UtilisateurRepository utilisateurRepository;
    // Injection du repository
    public NotificationService(NotificationRepository notificationRepository, UtilisateurRepository utilisateurRepository){
        this.notificationRepository = notificationRepository;
        this.utilisateurRepository = utilisateurRepository;
    }


    public Notification creerNotification(String message, Utilisateur utilisateur) {

        Utilisateur managedUser = utilisateurRepository.findById(utilisateur.getId())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        Notification notification = new Notification();
        notification.setMessage(message);
        notification.setUtilisateur(managedUser);

        return notificationRepository.save(notification);
    }

    // Modifier une notification
    public Notification modifierNotification(Long id, Notification notificationDetails) {
        Optional<Notification> notificationOpt = notificationRepository.findById(id);

        if (notificationOpt.isPresent()) {
            Notification notification = notificationOpt.get();

            notification.setMessage(notificationDetails.getMessage());
            notification.setUtilisateur(notificationDetails.getUtilisateur());

            return notificationRepository.save(notification);
        }

        throw new RuntimeException("Notification non trouvée avec l'id : " + id);
    }
    // Supprimer une notification
    public void supprimerNotification(Long id) {
        Optional<Notification> notificationOpt = notificationRepository.findById(id);
        if (notificationOpt.isPresent()) {
            notificationRepository.delete(notificationOpt.get());
        } else {
            throw new RuntimeException("Notification non trouvée avec l'id : " + id);
        }
    }

    // Lister toutes les notifications d'un utilisateur
    public List<Notification> listeNotificationsDunUtilisateur(Utilisateur utilisateur) {
        return notificationRepository.findByUtilisateur_Id(utilisateur.getId());
    }

    // Rechercher une notification par son ID
    public Notification rechercherNotification(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification non trouvée avec l'id : " + id));
    }
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    public Utilisateur findById(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
    }

    public Notification ajouterNotification(Notification notification) {
        return notificationRepository.save(notification);
    }


}