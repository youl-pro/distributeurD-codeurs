package com.distribudecodeur.controller;

// Import des entités et services nécessaires
import com.distribudecodeur.entity.Client; // Entité Client
import com.distribudecodeur.entity.Decodeur; // Entité Décodeur
import com.distribudecodeur.repository.ClientRepository; // Repository Client pour opérations CRUD directes
import com.distribudecodeur.service.ClientService; // Service Client pour logique métier
import com.distribudecodeur.service.DecodeurService; // Service Décodeur pour logique métier
import org.springframework.http.ResponseEntity; // Pour construire les réponses HTTP
import org.springframework.web.bind.annotation.*; // Pour annotations REST

import java.util.List; // Pour gérer des listes

// ===================== ANNOTATIONS DU CONTROLEUR =====================
// Indique que c'est un contrôleur REST (JSON par défaut)
@RestController
// Route de base pour toutes les requêtes concernant les clients
@RequestMapping("/api/clients")
// Autorise CORS uniquement pour l'origine du front React (port 5173)
@CrossOrigin(origins = "http://localhost:5173")
public class ClientController {

    // Injection des services et repository
    private final ClientService clientService;
    private final ClientRepository clientRepo;
    private final DecodeurService decodeurService;

    // Constructeur pour initialiser les services et repository
    public ClientController(
            ClientService clientService,
            DecodeurService decodeurService,
            ClientRepository clientRepo
    ) {
        this.clientService = clientService;
        this.decodeurService = decodeurService;
        this.clientRepo = clientRepo;
    }

    // ===================== AJOUT D'UN CLIENT =====================
    // Requête POST pour ajouter un nouveau client
    @PostMapping
    public Client ajouterClient(@RequestBody Client client) {
        return clientService.ajouterClient(client); // Retourne le client ajouté
    }

    // ===================== SUPPRESSION D'UN CLIENT =====================
    // Requête DELETE pour supprimer un client par son ID
    @DeleteMapping("/{id}")
    public void supprimerClient(@PathVariable Long id) {
        clientService.supprimerClient(id); // Supprime le client correspondant
    }

    // ===================== RETIRER UN DÉCODEUR D'UN CLIENT =====================
    // Requête DELETE pour retirer un décodeur spécifique d’un client
    @DeleteMapping("/{id}/decodeurs/{decodeurId}")
    public Client retirerDecodeur(@PathVariable Long id, @PathVariable Long decodeurId) {
        return clientService.retirerDecodeur(id, decodeurId); // Retourne le client mis à jour
    }

    // ===================== LISTER LES DÉCODEURS D'UN CLIENT =====================
    // Requête GET pour obtenir la liste des décodeurs d’un client donné
    @GetMapping("/{id}/decodeurs")
    public List<Decodeur> getDecodeursClient(@PathVariable Long id) {
        return clientService.getDecodeursClient(id); // Retourne la liste de décodeurs
    }

    // ===================== LISTER TOUS LES CLIENTS =====================
    // Requête GET pour récupérer tous les clients
    @GetMapping
    public List<Client> listeClients() {
        return clientService.getAllClients(); // Retourne la liste complète
    }

    // ===================== CRÉER ET ASSIGNER UN DÉCODEUR À UN CLIENT =====================
    // Requête POST pour créer un décodeur et l’assigner au client
    @PostMapping("/{clientId}/decodeurs")
    public ResponseEntity<Decodeur> creerDecodeurPourClient(
            @PathVariable Long clientId,
            @RequestBody Decodeur decodeur
    ) {
        // Appelle le service pour créer et assigner le décodeur, retourne la réponse
        return ResponseEntity.ok(
                clientService.creerEtAssignerDecodeur(clientId, decodeur)
        );
    }
}