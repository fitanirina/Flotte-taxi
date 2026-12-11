# 🚕 Flotte-taxi — Gestion de flotte de taxis

Application web de gestion d'une flotte de taxis :
**backend Spring Boot (API REST)** + **frontend Angular (SPA)** + **PostgreSQL**.

Interface en français, devise **MGA (ariary)**, fuseau **Africa/Antananarivo**.

> 📄 Voir [`docs/CONCEPTION.md`](docs/CONCEPTION.md) pour l'architecture, le modèle de données
> et la liste des écrans.

---

## Prérequis

| Outil | Version | Usage |
|---|---|---|
| **Java (JDK)** | **17** ou + | compiler et lancer le backend |
| **Maven** | 3.9+ | build du backend (`mvn`) |
| **Node.js** | 20.19+ ou 22.12+ | compiler le frontend |
| **VS Code** | dernière version | IDE recommandé |
| PostgreSQL | 17 | base de production (**facultatif** : un profil `dev` H2 est fourni) |

**Extensions VS Code recommandées :**
`Extension Pack for Java` (`vscjava.vscode-java-pack`) et `Angular Language Service` (`angular.ng-template`).

---

## Démarrage rapide (backend)

```bash
cd backend

# 1) Lancer l'API en mode développement (base H2 en mémoire, aucun Docker requis)
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 2) Ouvrir la documentation Swagger
#    → http://localhost:8080/swagger-ui/index.html
```

### Comptes de démonstration (données de démo chargées au démarrage)

| Identifiant | Mot de passe | Rôle |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `manager` | `manager123` | MANAGER |
| `dispatcher` | `dispatcher123` | DISPATCHER |
| `user` | `user123` | USER |

> Les mots de passe sont hachés (BCrypt) et modifiables via `POST /api/v1/auth/change-password`.

### Lancer avec PostgreSQL (profil par défaut)

```bash
# Créer la base puis adapter user/password dans backend/src/main/resources/application.yml
psql -U postgres -c "CREATE DATABASE taxifleet;"
mvn spring-boot:run
```

Les migrations **Flyway** (`V1__schema.sql`, `V2__demo_data.sql`) s'exécutent automatiquement.

---

## Démarrage rapide (frontend)

```bash
cd frontend
npm install
npm start        # → http://localhost:4200 (proxy /api vers localhost:8080)
```

> Lancez d'abord le backend (port 8080) : le proxy `/api` du serveur de
> développement transmet les requêtes. Sans backend, l'application affiche
> « Serveur injoignable ».

**Session complète (deux terminaux) :**

1. `cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=dev`
2. `cd frontend && npm start`
3. Ouvrir <http://localhost:4200> → connexion avec `admin` / `admin123`.

**Dans VS Code** : ouvrir le workspace `Flotte-taxi.code-workspace`
(racine + backend + frontend + docs).

---

## Tests

```bash
cd backend
mvn test          # tests d'intégration (connexion, rôles 401/403/404, validation)
```

```bash
cd frontend
npm test          # tests unitaires (Vitest)
npm run build     # vérifie la compilation TypeScript du projet complet
```

---

## Structure du projet

```
Flotte-taxi/
├── backend/    → API Spring Boot (Maven) : /src/main/java/com/example/taxifleet/...
│                 config · controller/rest · dto · entity · repository · service
│                 exception · mapper · security · util
├── frontend/   → Application Angular (Material, standalone, lot 5 : socle + dashboard)
├── docs/       → conception, documentation API
└── README.md
```

---

## Route de l'API

Toutes les routes commencent par **`/api/v1`** (voir Swagger pour le détail) :

- `POST /api/v1/auth/login` · `POST /api/v1/auth/refresh` · `POST /api/v1/auth/logout`
- `GET|POST /api/v1/users` · `PATCH /api/v1/users/{id}` (ADMIN)

---

## Avancement du projet

| Lot | Contenu | État |
|---|---|---|
| 1 | Socle backend : sécurité JWT, migrations, comptes, erreurs, Swagger, tests | ✅ |
| 2 | Modules CRUD : chauffeurs, véhicules, clients (recherche, filtres, historique) | ✅ |
| 3 | Courses & attribution automatique (éligibilité, score, dérogations, transactions) | ✅ |
| 4 | Statistiques, revenus, disponibilité & paramètres admin | ✅ |
| 5 | Frontend Angular : socle, connexion, layout, dashboard, graphiques | ✅ |
| 6 | Frontend features : courses, CRUD, disponibilité, statistiques, réglages | ✅ |
| 7 | Docker Compose, README final, données démo, livraison | ⏳ |
