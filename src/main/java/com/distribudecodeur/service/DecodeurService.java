package com.distribudecodeur.service;

import com.distribudecodeur.entity.Client;
import com.distribudecodeur.entity.Decodeur;
import com.distribudecodeur.entity.Notification;
import com.distribudecodeur.entity.Utilisateur;
import com.distribudecodeur.repository.ClientRepository;
import com.distribudecodeur.repository.DecodeurRepository;
import com.distribudecodeur.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service // Déclare ce service pour Spring
public class DecodeurService {

    private final DecodeurRepository decodeurRepository;
    private final ClientRepository clientRepository;
    private final NotificationService notificationService;

    // Injection des repositories et du service Notification
    public DecodeurService(
            DecodeurRepository decodeurRepository,
            ClientRepository clientRepository,
            NotificationService notificationService
    ) {
        this.decodeurRepository = decodeurRepository;
        this.clientRepository = clientRepository;
        this.notificationService = notificationService;
    }

    // Obtenir l'état (allumé/éteint) d'un décodeur
    public boolean obtenirEtat(Long decodeurId) {
        Decodeur decodeur = decodeurRepository.findById(decodeurId)
                .orElseThrow(() -> new RuntimeException("Décodeur non trouvé avec l'id : " + decodeurId));
        return decodeur.isEtat();
    }

    // Redémarrer un décodeur et créer une notification
    public List<Notification> redemarrerDecodeur(Long id) {

        // Récupérer le décodeur par son id
        Decodeur d = decodeurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Décodeur non trouvé"));

        if(d.getClient() == null){
            throw  new RuntimeException("Ce decodeur n'est assigné à aucun client");
        }
        // Récupérer le client auquel le décodeur est associé
        Client client = clientRepository.findById(d.getClient().getId())
                .orElseThrow(() -> new RuntimeException("Client non trouvé"));

        String msg;

        // Si le décodeur est éteint, on le rallume
        if (!d.isEtat()) {
            d.setEtat(true);
            decodeurRepository.save(d); // Persiste le changement
            msg = "Décodeur redémarré et activé";
        } else {
            msg = "Redémarrage inutile : décodeur déjà actif";
        }

        // Création d'une notification propre avec le type du décodeur
        Notification notif = new Notification();
        notif.setMessage(msg);
        notif.setUtilisateur(client);
        notif.setDecodeurType(d.getType()); // Type HD/SD
        notificationService.ajouterNotification(notif);

        // Retourne toutes les notifications de ce client
        return notificationService.listeNotificationsDunUtilisateur(client);
    }

    // Ajouter une chaîne à un décodeur
    public Decodeur ajouterChaine(Long decodeurId, String chaine) {

        Decodeur decodeur = decodeurRepository.findById(decodeurId)
                .orElseThrow(() -> new RuntimeException("Décodeur non trouvé"));

        decodeur.ajouterChaine(chaine); // Méthode métier de l'entité
        Decodeur saved = decodeurRepository.save(decodeur);

        // Créer une notification pour le client si existant
        Utilisateur user = saved.getClient();
        if (user != null) {
            notificationService.creerNotification(
                    "Chaîne ajoutée : " + chaine,
                    user
            );
        }

        return saved;
    }

    // Retirer une chaîne d’un décodeur
    public Decodeur retirerChaine(Long decodeurId, String chaine) {
        Decodeur decodeur = decodeurRepository.findById(decodeurId)
                .orElseThrow(() -> new RuntimeException("Décodeur non trouvé avec l'id : " + decodeurId));

        decodeur.retirerChaine(chaine);

        return decodeurRepository.save(decodeur);
    }

    // Récupérer tous les décodeurs
    public List<Decodeur> getAllDecodeurs() {
        return decodeurRepository.findAll();
    }

    // Méthode utilitaire pour notifier un utilisateur
    public Notification notifierActionDecodeur(String message, Utilisateur utilisateur) {
        Notification notification = new Notification();
        notification.setMessage(message);
        notification.setUtilisateur(utilisateur);

        return notificationService.ajouterNotification(notification);
    }

    // Activer ou désactiver un décodeur
    public Decodeur toggleEtat(Long id) {

        Decodeur d = decodeurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Décodeur non trouvé"));

        d.setEtat(!d.isEtat()); // Toggle état
        Decodeur saved = decodeurRepository.save(d);

        // Créer une notification pour le client
        Client client = saved.getClient();
        if (client != null) {
            String msg = saved.isEtat()
                    ? "Décodeur activé"
                    : "Décodeur désactivé";
            notificationService.creerNotification(msg, client);
        }

        return saved;
    }

    // Retirer un décodeur d'un client sans le supprimer
    public Decodeur retirerDecodeur(Long clientId, Long decodeurId) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client non trouvé"));

        Decodeur decodeur = decodeurRepository.findById(decodeurId)
                .orElseThrow(() -> new RuntimeException("Décodeur non trouvé"));

        // Casser la relation côté propriétaire (Decodeur)
        decodeur.setClient(null);

        Decodeur saved = decodeurRepository.save(decodeur);

        return saved;
    }
}