# Gestion de décodeurs

Application web full-stack pour gérer des clients, leurs décodeurs, les chaînes de chaque décodeur et les notifications envoyées aux clients. Elle comprend deux interfaces : une pour l'**administrateur** et une pour le **client**.

Projet de session du cours **INF 1007 – Conception de logiciels** (Université du Québec à Trois-Rivières, session Hiver 2026).

## Fonctionnalités

Les 10 cas d'utilisation de l'énoncé sont implémentés :

1. Authentification (client ou administrateur)
2. Création d'un client
3. Suppression d'un client
4. Assigner un décodeur à un client
5. Afficher la liste des décodeurs d'un client
6. Retirer un décodeur de la liste d'un client
7. Obtenir l'état (allumé / éteint) d'un décodeur
8. Redémarrer un décodeur (avec notification au client)
9. Ajouter une chaîne à un décodeur
10. Retirer une chaîne d'un décodeur

**Interface administrateur** : gestion des utilisateurs (ajout, suppression), création et retrait de décodeurs par client, gestion des chaînes, allumage/extinction et redémarrage des décodeurs.

**Interface client** : consultation de ses décodeurs (type, état, chaînes) et de ses notifications.

## Captures d'écran

| Connexion | Admin – clients |
|---|---|
| ![Connexion](docs/login.png) | ![Admin clients](docs/admin-clients.png) |

| Admin – décodeurs | Espace client |
|---|---|
| ![Admin décodeurs](docs/admin-decodeurs.png) | ![Client](docs/client.png) |

## Technologies

| Partie | Technologies |
|---|---|
| Back-end | Java 17, Spring Boot 4, Spring Data JPA (Hibernate), Gradle |
| Base de données | MySQL |
| Front-end | React (Vite), React Router, Bootstrap et Bootstrap Icons |

## Architecture

Le back-end suit une architecture en couches : `controller` → `service` → `repository` → `entity`.

- **Héritage JPA (JOINED)** : `Utilisateur` est la classe parente de `Client` et `Admin`, chacun avec sa propre table.
- **Relations** : un `Client` possède plusieurs `Decodeur` (OneToMany) ; un `Utilisateur` reçoit plusieurs `Notification`.
- **DTO** : `LoginRequest` pour l'authentification.
- Le mot de passe n'est jamais renvoyé dans les réponses JSON (`WRITE_ONLY`).

```
DistribuDecodeur/
├── src/main/java/com/distribudecodeur/
│   ├── controller/   # API REST
│   ├── service/      # logique métier
│   ├── repository/   # accès aux données (Spring Data JPA)
│   ├── entity/       # entités JPA
│   └── dto/
├── src/main/resources/application.properties
├── build.gradle
└── front/            # application React
    └── src/components/{Login,Admin,Clients}
```

## Installation et lancement

### Prérequis

- Java 17
- MySQL (par exemple via XAMPP ou MySQL Workbench)
- Node.js 18 ou plus

### 1. Base de données

```sql
CREATE DATABASE distribudecodeur;
```

Les tables sont créées automatiquement au premier démarrage (`spring.jpa.hibernate.ddl-auto=update`). Si ton utilisateur MySQL n'est pas `root` sans mot de passe, adapte `src/main/resources/application.properties`.

### 2. Back-end

À la racine du projet :

```bash
./gradlew bootRun
```

Le serveur démarre sur `http://localhost:8080`.

### 3. Créer un premier administrateur

Dans un autre terminal (PowerShell) :

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/admins -ContentType "application/json" -Body '{"nom":"admin1","motDePasse":"adminpass"}'
```

### 4. Front-end

```bash
cd front
npm install
npm run dev
```

L'application est disponible sur `http://localhost:5173`. Connecte-toi avec l'administrateur créé, puis ajoute des clients et des décodeurs depuis l'interface.

## API REST

| Méthode | Route | Description |
|---|---|---|
| POST | `/auth/login` | Authentification |
| GET / POST | `/api/admins` | Lister / créer des administrateurs |
| GET / POST | `/api/clients` | Lister / créer des clients |
| DELETE | `/api/clients/{id}` | Supprimer un client |
| GET / POST | `/api/clients/{id}/decodeurs` | Lister / créer et assigner un décodeur |
| DELETE | `/api/clients/{id}/decodeurs/{decodeurId}` | Retirer un décodeur d'un client |
| GET | `/api/decodeurs` | Lister tous les décodeurs |
| GET | `/api/decodeurs/{id}/etat` | Obtenir l'état d'un décodeur |
| POST | `/api/decodeurs/{id}/redemarrer` | Redémarrer (génère une notification) |
| PUT | `/api/decodeurs/{id}/toggle` | Allumer / éteindre |
| POST / DELETE | `/api/decodeurs/{id}/chaines?chaine=...` | Ajouter / retirer une chaîne |
| GET | `/api/notifications/client/{id}` | Notifications d'un client |

## Principes GRASP appliqués

| Principe | Application dans le projet |
|---|---|
| **Information Expert** | `Decodeur` gère ses propres chaînes (`ajouterChaine`, `retirerChaine`) et `Client` gère sa liste de décodeurs (`retirerDecodeur`), car ce sont eux qui détiennent les données. |
| **Controller** | Chaque contrôleur REST reçoit la requête, puis délègue au service sans contenir de logique métier. |
| **Pure Fabrication** | Les services (`ClientService`, `DecodeurService`, `NotificationService`, etc.) sont des classes techniques qui ne représentent pas un concept du domaine, mais qui gardent les entités simples. |
| **Indirection** | Les repositories s'interposent entre les services et la base de données, ce qui réduit le couplage. |
| **Low Coupling / High Cohesion** | Une classe de service par responsabilité : `NotificationService` ne gère que les notifications, `ClientService` que les clients. |
| **Polymorphism** | `Client` et `Admin` héritent de `Utilisateur` : l'authentification fonctionne de la même façon pour les deux. |

## Démarche et apprentissages

- **Concevoir avant de coder** : j'ai commencé par une phase d'analyse (backlog priorisé, diagramme de classes, dictionnaire de classes, choix du langage, des frameworks et du type d'application), puis j'ai implémenté en gardant le code cohérent avec cette conception.
- **Méthode agile inspirée de XP** : itérations courtes d'une à deux semaines, backlog priorisé, auto-revue à la fin de chaque sprint et livraison incrémentale.
- **Architecture en couches avec Spring Boot** : séparer contrôleurs, services, repositories et entités rend le code plus clair et plus facile à faire évoluer.
- **Persistance avec JPA / Hibernate** : héritage JOINED, relations OneToMany / ManyToOne, et gestion des relations bidirectionnelles en JSON avec des références nommées (`@JsonManagedReference` / `@JsonBackReference`).
- **Intégration front-end / back-end** : une API REST consommée par une application React, avec gestion du CORS et de l'état côté client.
- **Les diagrammes de séquence et le code doivent rester alignés** : en relisant mon code à la fin, j'ai repéré des écarts avec ma conception initiale (par exemple, c'est le service et non l'entité `Decodeur` qui modifie l'état lors d'un redémarrage). Réviser la conception en même temps que le code évite ces dérives.
- **Notifications** : prévues dans la conception mais seulement simulées dans une première version, elles sont maintenant entièrement implémentées (création, stockage et affichage côté client).

## Pistes d'amélioration

- Appliquer pleinement Information Expert : `DecodeurService` devrait appeler `redemarrer()` et `eteindre()` de l'entité `Decodeur` plutôt que modifier l'état lui-même.
- Remplacer le `instanceof Client` du contrôleur d'authentification par du polymorphisme.
- Hacher les mots de passe (BCrypt) et ajouter une vraie authentification (Spring Security avec JWT).
- Protéger les routes du front et conserver la session après un rafraîchissement de la page.
- Ajouter des tests unitaires et d'intégration.

## Contexte académique

Cours INF 1007 – Conception de logiciels, Département de mathématiques et d'informatique, UQTR. Professeur : William Flageol.
