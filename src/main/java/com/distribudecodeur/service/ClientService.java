package com.distribudecodeur.service;

import com.distribudecodeur.repository.ClientRepository;
import com.distribudecodeur.repository.DecodeurRepository;
import com.distribudecodeur.entity.Client;
import com.distribudecodeur.entity.Decodeur;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service // Déclare un service Spring pour la logique métier Client
public class ClientService {

    private final ClientRepository clientRepository;
    private final DecodeurRepository decodeurRepository; // Repository pour gérer les décodeurs

    public ClientService(ClientRepository clientRepository, DecodeurRepository decodeurRepository) {
        this.clientRepository = clientRepository;
        this.decodeurRepository = decodeurRepository;
    }

    // Ajouter un client
    public Client ajouterClient(Client client) {
        return clientRepository.save(client); // Persiste le client dans la base
    }

    // Supprimer un client existant par son id
    public void supprimerClient(Long clientId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client non trouvé avec l'id : " + clientId));

        clientRepository.delete(client);
    }

    /*
    // Méthodes commentées : assignation et récupération des décodeurs
    public Client assignerDecodeur(Long clientId, Decodeur decodeur) {...}
    public List<Decodeur> getDecodeursClient(Long clientId) {...}
    */

    // Créer un décodeur et l'assigner à un client
    public Decodeur creerEtAssignerDecodeur(Long clientId, Decodeur decodeur) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client non trouvé"));

        decodeur.setClient(client); // Lien client → décodeur

        Decodeur saved = decodeurRepository.save(decodeur); // Persister le décodeur

        client.getDecodeurs().add(saved); // Ajouter le décodeur à la liste du client

        clientRepository.save(client); // Synchroniser la relation côté client

        return saved; // Retourner le décodeur créé
    }

    // Retirer un décodeur d’un client sans le supprimer de la BDD
    @Transactional // Assure que toutes les opérations sont dans une seule transaction
    public Client retirerDecodeur(Long clientId, Long decodeurId) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client non trouvé avec l'id : " + clientId));

        Decodeur decodeur = decodeurRepository.findById(decodeurId)
                .orElseThrow(() -> new RuntimeException("Décodeur non trouvé avec l'id : " + decodeurId));

        // Dissociation côté décodeur
        if (decodeur.getClient() != null && decodeur.getClient().getId().equals(clientId)) {
            decodeur.setClient(null);
            decodeurRepository.save(decodeur); // Persister la dissociation
        }

        // Retirer le décodeur de la liste du client
        client.getDecodeurs().removeIf(d -> d.getId().equals(decodeurId));

        clientRepository.save(client); // Sauvegarder la mise à jour côté client

        return client; // Retourner le client mis à jour
    }

    // Récupérer tous les clients
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    // Récupérer un client par son id
    public Client getClientById(Long clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException(
                        "Client non trouvé avec l'id : " + clientId
                ));
    }

    // Récupérer la liste des décodeurs d’un client
    public List<Decodeur> getDecodeursClient(Long clientId) {

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client non trouvé avec l'id : " + clientId));

        return client.getDecodeurs(); // Retourne les décodeurs associés
    }
}