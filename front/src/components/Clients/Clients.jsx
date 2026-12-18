// Import des hooks React pour gérer le state et les effets secondaires
import { useEffect, useState } from "react";

// Import du CSS et JS de Bootstrap pour le style et les composants interactifs
import 'bootstrap/dist/css/bootstrap.min.css';
import 'bootstrap/dist/js/bootstrap.bundle.min.js';

// Déclaration du composant Clients
// clientConnecte : objet représentant le client connecté, passé en props
export const Clients = ({ clientConnecte }) => {

  // ===================== STATE =====================
  // Liste des notifications du client
  const [notifications, setNotifications] = useState([]);
  // Stocke les erreurs éventuelles lors de la récupération des notifications
  const [error, setError] = useState(null);

  // ===================== CHARGEMENT DES NOTIFICATIONS =====================
  useEffect(() => {
    // Si le client n'a pas d'ID, on ne fait rien
    if (!clientConnecte?.id) return;

    // Récupération des notifications depuis l'API
    fetch(`http://127.0.0.1:8080/api/notifications/client/${clientConnecte.id}`)
      .then(res => {
        // Vérification du status HTTP
        if (!res.ok) throw new Error("Erreur HTTP " + res.status);
        return res.json(); // Conversion de la réponse en JSON
      })
      .then(data => {
        setNotifications(data || []); // Mise à jour du state notifications
        setError(null); // Réinitialisation de l'erreur
      })
      .catch(err => setError(err.message)); // En cas d'erreur, on stocke le message
  }, [clientConnecte?.id]); // Dépendance : se relance si l'ID du client change

  // Si le client n'est pas encore chargé, on affiche un message de chargement
  if (!clientConnecte) return <p>Chargement...</p>;

  // ===================== RENDER =====================
  return (
    <div className="container mt-4">

      {/* Informations du client */}
      <div className="card shadow-sm mb-4">
        <div className="card-body text-center">
          {/* Nom du client */}
          <h3 className="mb-2">{clientConnecte.nom}</h3>
          {/* ID du client */}
          <p className="mb-0"><strong>ID:</strong> {clientConnecte.id}</p>
        </div>
      </div>

      {/* Liste des décodeurs du client */}
      <div className="card shadow-sm mb-4">
        <div className="card-header bg-primary text-white">
          Décodeurs
        </div>

        <div className="card-body">
          <ul className="list-group">

            {clientConnecte.decodeurs?.map(d => (
              <li key={d.id} className="list-group-item">

                {/* Type et état du décodeur */}
                <div className="d-flex justify-content-between">
                  <strong>{d.type}</strong>
                  {/* Affiche un cercle vert si allumé, rouge si éteint */}
                  <span>{d.etat ? "🟢 Allumé" : "🔴 Éteint"}</span>
                </div>

                {/* Chaînes du décodeur */}
                <div className="mt-1">
                  <small className="text-muted">
                    Chaînes :{" "}
                    {d.chaines?.length > 0
                      ? d.chaines.join(", ") // Liste des chaînes séparées par une virgule
                      : "Aucune chaîne"} 
                  </small>
                </div>

              </li>
            ))}

          </ul>
        </div>
      </div>

      {/* Notifications du client */}
      <div className="card shadow-sm">
        <div className="card-header bg-warning">
          Notifications
        </div>

        <div className="card-body">

          {/* Affichage des erreurs éventuelles */}
          {error && <p className="text-danger">❌ {error}</p>}

          {/* Liste des notifications */}
          {(!notifications || notifications.length === 0) ? (
            <p>Aucune notification</p> // Si aucune notification
          ) : (
            <ul className="list-group">

              {notifications.map(n => {

                // Conversion de la date d'envoi au format français si disponible
                const date = n.dateEnvoi
                  ? new Date(n.dateEnvoi).toLocaleString("fr-FR")
                  : "";

                return (
                  <li key={n.id} className="list-group-item d-flex justify-content-between align-items-center">

                    {/* Message de la notification */}
                    <div>
                      <strong>{n.decodeurType || "Décodeur"}</strong>
                      {" → "}
                      {n.message}
                    </div>

                    {/* Date d'envoi */}
                    <small className="text-muted">
                      {date}
                    </small>

                  </li>
                );
              })}

            </ul>
          )}

        </div>
      </div>

    </div>
  );
};