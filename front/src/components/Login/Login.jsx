// Import des hooks React pour gérer le state
import { useState } from "react";
// Import de useNavigate pour rediriger l'utilisateur après connexion
import { useNavigate } from "react-router-dom";
// Import du CSS de Bootstrap pour le style
import "bootstrap/dist/css/bootstrap.min.css";

// Déclaration du composant Login
// setClientConnecte et setAdminConnecte sont des props pour stocker l'utilisateur connecté
export const Login = ({ setClientConnecte, setAdminConnecte }) => {
  // ===================== STATE =====================
  // Nom saisi dans le formulaire
  const [nom, setNom] = useState("");
  // Mot de passe saisi dans le formulaire
  const [motDePasse, setMotDePasse] = useState("");
  // Stocke les messages d'erreur
  const [error, setError] = useState("");
  // Hook pour naviguer vers une autre route
  const navigate = useNavigate();

  // ===================== GESTION CONNEXION =====================
  const gererConnexion = async (e) => {
    e.preventDefault(); // Empêche le rechargement de la page à la soumission

    try {
      // Requête POST vers l'API de login
      const res = await fetch("http://localhost:8080/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ nom, motDePasse }) // Envoie le nom et mot de passe
      });

      const data = await res.json(); // Convertit la réponse en JSON

      // Si la requête échoue
      if (!res.ok) {
        setError(data.error || "Erreur login"); // Affiche le message d'erreur
        return;
      }

      // Si le rôle est CLIENT
      if (data.role === "CLIENT") {
        setClientConnecte(data); // Stocke le client connecté
        navigate("/client"); // Redirige vers la page client
      }
      // Si le rôle est ADMIN
      else if (data.role === "ADMIN") {
        setAdminConnecte(data); // Stocke l'admin connecté
        navigate("/admin"); // Redirige vers la page admin
      }

    } catch (err) {
      // En cas d'erreur serveur
      setError("Erreur serveur");
    }
  };

  // ===================== RENDER =====================
  return (
    <div className="d-flex justify-content-center align-items-center vh-100">

      {/* CARD TRANSPARENTE pour le formulaire de connexion */}
      <div
        className="card border-0 p-4 text-white"
        style={{
          width: "380px",
          background: "rgba(0,0,0,0.35)",   // Couleur semi-transparente
          backdropFilter: "blur(10px)",     // Flou derrière la carte
          WebkitBackdropFilter: "blur(10px)", // Compatibilité Safari
          border: "1px solid rgba(255,255,255,0.15)" // Bordure semi-transparente
        }}
      >
        {/* Titre du formulaire */}
        <h3 className="text-center mb-1">Connexion</h3>
        <p className="text-center text-light small mb-4">
          Accédez à votre espace
        </p>

        <form onSubmit={gererConnexion}>

          {/* INPUT NOM */}
          <div className="mb-3">
            <label className="form-label text-light">Nom</label>
            <input
              type="text"
              className="form-control bg-transparent text-white border-light"
              value={nom} // Valeur du state nom
              onChange={(e) => setNom(e.target.value)} // Mise à jour du state nom
              placeholder="Votre nom"
            />
          </div>

          {/* INPUT MOT DE PASSE */}
          <div className="mb-3">
            <label className="form-label text-light">Mot de passe</label>
            <input
              type="password"
              className="form-control bg-transparent text-white border-light"
              value={motDePasse} // Valeur du state motDePasse
              onChange={(e) => setMotDePasse(e.target.value)} // Mise à jour du state motDePasse
              placeholder="••••••••"
            />
          </div>

          {/* AFFICHAGE DES ERREURS */}
          {error && (
            <div className="alert alert-danger py-2 text-center">
              {error}
            </div>
          )}

          {/* BOUTON CONNEXION */}
          <button className="btn btn-primary w-100 mt-2">
            Se connecter
          </button>
        </form>
      </div>
    </div>
  );
};