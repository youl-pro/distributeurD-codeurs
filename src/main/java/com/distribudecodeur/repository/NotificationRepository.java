package com.distribudecodeur.repository;

import com.distribudecodeur.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// Repository pour Notification : interface qui permet d'accéder à la table "notifications" via JPA
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Méthode pour récupérer toutes les notifications d'un utilisateur spécifique
    // Utilise la convention Spring Data JPA pour accéder à l'id de l'utilisateur lié
    List<Notification> findByUtilisateur_Id(Long utilisateurId);
}