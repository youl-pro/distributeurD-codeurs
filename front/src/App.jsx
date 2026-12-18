// Import des hooks React pour gérer le state
import { useState } from "react";
// Import des composants nécessaires pour le routage
import { BrowserRouter as Router, Routes, Route } from "react-router-dom";
// Import du CSS et JS de Bootstrap pour le style et les composants interactifs
import 'bootstrap/dist/css/bootstrap.min.css';
import 'bootstrap/dist/js/bootstrap.bundle.min.js';
// Import du CSS spécifique à l'application
import './App.css';

// Import des composants de l'application
import { Login } from './components/Login/Login';
import { Clients } from './components/Clients/Clients';
import { Admin } from "./components/Admin/Admin";

// Composant principal de l'application
function App() {
  // ===================== STATE =====================
  // Stocke le client connecté (null si aucun)
  const [clientConnecte, setClientConnecte] = useState(null);
  // Stocke l'admin connecté (null si aucun)
  const [adminConnecte, setAdminConnecte] = useState(null);

  // ===================== RENDER =====================
  return (
    // Le Router englobe l'application pour permettre la navigation entre les pages
    <Router>
      <Routes>
        {/* Route par défaut : page de connexion */}
        <Route
          path="/"
          element={
            <Login
              setClientConnecte={setClientConnecte} // Permet au composant Login de mettre à jour le client connecté
              setAdminConnecte={setAdminConnecte}   // Permet au composant Login de mettre à jour l'admin connecté
            />
          }
        />

        {/* Route pour la page client */}
        <Route
          path="/client"
          element={
            <Clients
              clientConnecte={clientConnecte} // Transmet le client connecté au composant Clients
            />
          }
        />

        {/* Route pour la page admin */}
        <Route
          path="/admin"
          element={
            <Admin
              adminConnecte={adminConnecte} // Transmet l'admin connecté au composant Admin
            />
          }
        />
      </Routes>
    </Router>
  );
}

// Export du composant principal pour le rendu dans index.js
export default App;