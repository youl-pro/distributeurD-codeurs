// Import des hooks React
import { useState, useEffect } from "react";

// Import du CSS et JS de Bootstrap pour le style et les composants interactifs
import 'bootstrap/dist/css/bootstrap.min.css';
import 'bootstrap/dist/js/bootstrap.bundle.min.js';
import 'bootstrap-icons/font/bootstrap-icons.css';

// Déclaration du composant Admin
export const Admin = () => {

  // ===================== STATE PRINCIPAL =====================
  // Détermine la page actuellement affichée ("clients" ou "decodeurs")
  const [page, setPage] = useState("clients");

  // Liste des clients récupérés depuis le serveur
  const [clients, setClients] = useState([]);

  // Liste des décodeurs récupérés depuis le serveur
  const [decodeurs, setDecodeurs] = useState([]);

  // ===================== FORMULAIRE UTILISATEUR =====================
  // Contient les informations du nouvel utilisateur à ajouter
  const [newUser, setNewUser] = useState({ nom: "", motDePasse: "", role: "CLIENT" });

  // Booléen pour afficher ou cacher le formulaire d'ajout utilisateur
  const [showUserForm, setShowUserForm] = useState(false);

  // Décodeur sélectionné (utilisé si nécessaire dans certaines actions)
  const [selectedDecodeur, setSelectedDecodeur] = useState({});

  // Objet contenant les nouvelles chaînes pour chaque décodeur (clé = id du décodeur)
  const [newChaine, setNewChaine] = useState({});

  // ===================== CHARGEMENT INITIAL DES DONNÉES =====================
  useEffect(() => {
    // Fonction pour récupérer la liste des clients depuis l'API
    const fetchClients = async () => {
      try {
        const res = await fetch("http://localhost:8080/api/clients");
        const data = await res.json();
        setClients(data);
      } catch (err) {
        console.error("Erreur fetch clients:", err);
      }
    };

    // Fonction pour récupérer la liste des décodeurs depuis l'API
    const fetchDecodeurs = async () => {
      try {
        const res = await fetch("http://localhost:8080/api/decodeurs");
        const data = await res.json();
        setDecodeurs(data);
      } catch (err) {
        console.error("Erreur fetch decodeurs:", err);
      }
    };

    // Appel des deux fonctions pour initialiser les données
    fetchClients();
    fetchDecodeurs();
  }, []);

  // ===================== AJOUT UTILISATEUR =====================
  const ajouterUtilisateur = async (e) => {
    e.preventDefault(); // Empêche le rechargement de la page lors du submit
    try {
      // Appel API POST pour ajouter un utilisateur
      const res = await fetch("http://localhost:8080/api/clients", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(newUser)
      });

      // Récupération de l'utilisateur créé et ajout à la liste des clients
      const data = await res.json();
      setClients([...clients, data]);

      // Réinitialisation du formulaire
      setNewUser({ nom: "", motDePasse: "", role: "CLIENT" });
      setShowUserForm(false);
    } catch (err) {
      console.error(err);
    }
  };

  // ===================== SUPPRESSION CLIENT =====================
  const supprimerClient = async (id) => {
    try {
      // Appel API DELETE pour supprimer le client
      await fetch(`http://localhost:8080/api/clients/${id}`, { method: "DELETE" });

      // Mise à jour locale pour retirer le client de la liste
      setClients(clients.filter(c => c.id !== id));
    } catch (err) {
      console.error("Erreur suppression client:", err);
    }
  };

  // ===================== CRÉER DÉCODEUR POUR CLIENT =====================
  const creerDecodeurPourClient = async (clientId) => {
    try {
      const type = prompt("Type du décodeur ?");
      if (!type) return; // Si aucune valeur, on quitte la fonction

      // Appel API POST pour créer un nouveau décodeur pour le client
      const res = await fetch(
        `http://localhost:8080/api/clients/${clientId}/decodeurs`,
        {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ type, etat: false, chaines: [] })
        }
      );

      if (!res.ok) throw new Error("Erreur création décodeur");

      // Récupération du nouveau décodeur et mise à jour des states
      const newDecodeur = await res.json();
      setClients(prev => prev.map(c => c.id === clientId ? { ...c, decodeurs: [...(c.decodeurs || []), newDecodeur] } : c));
      setDecodeurs(prev => [...prev, newDecodeur]);
    } catch (err) {
      console.error(err);
      alert("Impossible de créer le décodeur");
    }
  };

  // ===================== RETIRER DÉCODEUR =====================
  const retirerDecodeur = async (clientId, decodeurId) => {
    try {
      if (!clientId || !decodeurId) {
        alert("clientId ou decodeurId manquant");
        return;
      }

      // Appel API DELETE pour retirer le décodeur
      await fetch(`http://localhost:8080/api/clients/${clientId}/decodeurs/${decodeurId}`, { method: "DELETE" });

      // Mise à jour locale du client et des décodeurs
      setClients(prev => prev.map(c => c.id === clientId ? { ...c, decodeurs: (c.decodeurs || []).filter(d => Number(d.id) !== Number(decodeurId)) } : c));
      setDecodeurs(prev => prev.map(d => Number(d.id) === Number(decodeurId) ? { ...d, client: null } : d));
    } catch (err) {
      console.error("Erreur retrait décodeur:", err);
    }
  };

  // ===================== AJOUT CHAÎNE =====================
  const ajouterChaine = async (decodeurId, chaine) => {
    try {
      const res = await fetch(
        `http://localhost:8080/api/decodeurs/${decodeurId}/chaines?chaine=${encodeURIComponent(chaine)}`,
        { method: "POST" }
      );
      if (!res.ok) throw new Error("Erreur ajout chaîne");

      const updatedDecodeur = await res.json();
      setDecodeurs(prev => prev.map(d => d.id === decodeurId ? updatedDecodeur : d));
      alert("Chaîne ajoutée avec succès");
    } catch (err) {
      console.error(err);
      alert("Impossible d'ajouter la chaîne");
    }
  };

  // ===================== SUPPRESSION CHAÎNE =====================
  const supprimerChaine = async (decodeurId, chaine) => {
    try {
      const res = await fetch(
        `http://localhost:8080/api/decodeurs/${decodeurId}/chaines?chaine=${encodeURIComponent(chaine)}`,
        { method: "DELETE" }
      );
      if (!res.ok) throw new Error("Erreur suppression chaîne");

      const updatedDecodeur = await res.json();
      setDecodeurs(prev => prev.map(d => d.id === decodeurId ? updatedDecodeur : d));
      alert("Chaîne supprimée");
    } catch (err) {
      console.error(err);
      alert("Impossible de supprimer la chaîne");
    }
  };

  // ===================== REDÉMARRER DÉCODEUR =====================
  const redemarrerDecodeur = async (decodeurId) => {
    try {
      const res = await fetch(
        `http://localhost:8080/api/decodeurs/${decodeurId}/redemarrer`,
        { method: "POST" }
      );
      if (!res.ok) throw new Error(await res.text());

      const notifications = await res.json();
      const lastNotif = notifications[notifications.length - 1];
      const date = new Date(lastNotif.dateEnvoi).toLocaleString("fr-FR");

      alert(`${lastNotif.message}\n📅 ${date}`);

      const updated = await fetch("http://localhost:8080/api/decodeurs");
      setDecodeurs(await updated.json());
    } catch (err) {
      console.error(err);
      alert("Impossible de redémarrer le décodeur");
    }
  };

  // ===================== TOGGLE ÉTAT DÉCODEUR =====================
  const toggleEtatDecodeur = async (id) => {
    try {
      const res = await fetch(
        `http://localhost:8080/api/decodeurs/${id}/toggle`,
        { method: "PUT" }
      );
      if (!res.ok) throw new Error("Erreur toggle");

      await res.json();
      const updated = await fetch("http://localhost:8080/api/decodeurs");
      setDecodeurs(await updated.json());
    } catch (err) {
      console.error(err);
      alert("Impossible de changer l'état");
    }
  };

  // ===================== RENDER =====================
  return (
    <div className="container mt-4">

      {/* MENU PRINCIPAL (NAVIGATION ADMIN) */}
      <div className="mb-4 text-start">
        <div className="dropdown">
          {/* BOUTON ADMIN (OUVRIR MENU) */}
          <a className="fw-bolder btn btn-danger text-white dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown" aria-expanded="false">
            Admin
          </a>
          {/* MENU DROPDOWN NAVIGATION */}
          <ul className="dropdown-menu bg-secondary">
            {/* NAVIGATION VERS PAGE CLIENTS */}
            <li><a className="dropdown-item text-danger fw-bolder" href="#" onClick={() => setPage("clients")}>Gestions Clients</a></li>
            {/* NAVIGATION VERS PAGE DÉCODEURS */}
            <li><a className="dropdown-item text-danger fw-bolder" href="#" onClick={() => setPage("decodeurs")}>Gestions Décodeurs</a></li>
          </ul>
        </div>
      </div>

      {/* ================= PAGE CLIENTS ================= */}
      {page === "clients" && (
        <div className="tableau-Gestion-clients">
          {/* TITRE + BOUTON AJOUT UTILISATEUR */}
          <h1 className="bg-white text-black">
            Gestions Utilisateurs
            <button className="btn btn-primary ms-2" onClick={() => setShowUserForm(true)}>Ajouter</button>
          </h1>

          {/* FORMULAIRE AJOUT UTILISATEUR */}
          {showUserForm && (
            <div className="card p-3 mb-3">
              <h4>Ajouter un utilisateur</h4>
              <form onSubmit={ajouterUtilisateur}>
                <input type="text" placeholder="Nom" className="form-control mb-2" value={newUser.nom} onChange={e => setNewUser({ ...newUser, nom: e.target.value })} required />
                <input type="password" placeholder="Mot de passe" className="form-control mb-2" value={newUser.motDePasse} onChange={e => setNewUser({ ...newUser, motDePasse: e.target.value })} required />
                <select className="form-select mb-2" value={newUser.role} onChange={e => setNewUser({ ...newUser, role: e.target.value })}>
                  <option value="CLIENT">Client</option>
                  <option value="ADMIN">Admin</option>
                </select>
                <button type="submit" className="btn btn-success me-2">Enregistrer</button>
                <button type="button" className="btn btn-secondary" onClick={() => setShowUserForm(false)}>Annuler</button>
              </form>
            </div>
          )}

          {/* TABLE CLIENTS */}
          <table className="table">
            <thead>
              <tr><th>#</th><th>Nom</th><th>ID</th><th>Décodeurs</th><th>Action</th></tr>
            </thead>
            <tbody>
              {clients.map((client, index) => (
                <tr key={client.id}>
                  <th>{index + 1}</th>
                  <td>{client.nom}</td>
                  <td>{client.id}</td>

                  {/* DECODEURS */}
                  <td>
                    <div className="d-flex flex-column">
                      {/* bouton + */}
                      <div className="d-flex align-items-center mb-2">
                        <button className="btn btn-success btn-sm me-2" title="Créer un décodeur" onClick={() => creerDecodeurPourClient(client.id)} >
                          <i className="bi bi-plus"></i>
                        </button>
                        {/* dropdown decodeurs */}
                        <div className="dropdown">
                          <a className="btn btn-secondary dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown" >
                            Liste de décodeurs
                          </a>
                          <ul className="dropdown-menu">
                            {(client.decodeurs || []).map(d => (
                              <li key={d.id} className="dropdown-item d-flex justify-content-between align-items-center" >
                                <span> {d.type} - {d.etat ? "Allumé" : "Éteint"} </span>
                                <button className="btn btn-danger btn-sm" onClick={() => retirerDecodeur(client.id, d.id)} >
                                  <i className="bi bi-trash"></i>
                                </button>
                              </li>
                            ))}
                          </ul>
                        </div>
                      </div>
                    </div>
                  </td>

                  {/* ACTION */}
                  <td>
                    <button className="btn btn-danger me-2" onClick={() => supprimerClient(client.id)} > Supprimer </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* ================= PAGE DÉCODEURS ================= */}
      {page === "decodeurs" && (
        <div className="Gestion-Decodeurs mt-4">
          <h1 className="bg-white text-black"> Gestion Décodeurs </h1>

          {/* TABLE DECODEURS */}
          <table className="table table-striped table-bordered shadow-sm">
            <thead className="table-danger">
              <tr>
                <th>#</th>
                <th>Type</th>
                <th>État</th>
                <th>Client</th>
                <th>Chaînes</th>
              </tr>
            </thead>
            <tbody>
              {decodeurs.map((decodeur, index) => (
                <tr key={decodeur.id}>
                  <th>{index + 1}</th>
                  <td>{decodeur.type}</td>
                  <td>
                    {decodeur.etat ? "Allumé" : "Éteint "}
                    <button className="btn btn-warning btn-sm" title="Redémarrer le décodeur" onClick={() => redemarrerDecodeur(decodeur.id)} >
                      <i className="bi bi-arrow-clockwise"></i>
                    </button>
                    {/* Toggle ON/OFF */}
                    <button className={`btn btn-sm ms-2 ${decodeur.etat ? "btn-danger" : "btn-success"}`} title="Activer / Désactiver" onClick={() => toggleEtatDecodeur(decodeur.id)} >
                      <i className={`bi ${decodeur.etat ? "bi-toggle-on" : "bi-toggle-off"}`} ></i>
                    </button>
                  </td>
                  <td>
                    {clients.find(c => c.decodeurs?.some(d => d.id === decodeur.id))?.nom || "Non attribué"}
                  </td>
                  <td>
                    <div className="d-flex align-items-center gap-2">
                      {/* INPUT */}
                      <input type="text" className="form-control form-control-sm" placeholder="Nouvelle chaîne" value={newChaine[decodeur.id] || ""} onChange={(e) => setNewChaine({ ...newChaine, [decodeur.id]: e.target.value })} />

                      {/* BOUTON AJOUT */}
                      <button className="btn btn-success btn-sm" onClick={() => {
                        const chaine = newChaine[decodeur.id];
                        if (!chaine) return alert("Entrer une chaîne");
                        ajouterChaine(decodeur.id, chaine);
                        setNewChaine({ ...newChaine, [decodeur.id]: "" });
                      }} >
                        <i className="bi bi-plus"></i>
                      </button>

                      {/* DROPDOWN CHAÎNES */}
                      <div className="dropdown">
                        <a className="btn btn-secondary btn-sm dropdown-toggle" href="#" data-bs-toggle="dropdown" >
                          Chaînes
                        </a>
                        <ul className="dropdown-menu">
                          {decodeur.chaines?.map((c, i) => (
                            <li key={i} className="dropdown-item d-flex justify-content-between align-items-center" >
                              <span>{c}</span>
                              {/* DELETE BUTTON */}
                              <button className="btn btn-sm btn-outline-danger ms-2" title="Supprimer la chaîne" onClick={() => supprimerChaine(decodeur.id, c)} >
                                <i className="bi bi-trash"></i>
                              </button>
                            </li>
                          ))}
                        </ul>
                      </div>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

    </div>
  );
};