# 🚕 Flotte-taxi — Gestion de flotte de taxis

Application web complète de gestion d'une flotte de taxis à **Antananarivo (Madagascar)** :

- **Backend** : API REST **Spring Boot 4** (Java **17**, Maven, PostgreSQL + Flyway, JWT, Swagger)
- **Frontend** : SPA **Angular 22** + **Angular Material** (interface entièrement en français)
- **Déploiement sans Docker (recommandé)** : profil **`dev`** + **H2 en mémoire** —
  un seul script ([`demarrer.bat`](demarrer.bat) / [`demarrer.sh`](demarrer.sh)),
  aucune installation de base, aucune conteneurisation
- **Variante Docker facultative** : `docker-compose.yml` (PostgreSQL 17 + API + application)

Devise **MGA (ariary)**, fuseau **Africa/Antananarivo**, 4 rôles, cycle de vie complet des courses
avec **attribution automatique par score pondéré explicable**.

> 📄 Architecture, modèle de données et écrans : [`docs/CONCEPTION.md`](docs/CONCEPTION.md)

---

## Fonctionnalités par rôle

| Rôle | Ce qu'il peut faire |
|---|---|
| **ADMIN** | Tout + gestion des comptes et des **paramètres** (poids de l'algorithme, commission, prix, catégories de paiement) |
| **MANAGER** | Tout le pilotage : courses, CRUD chauffeurs/véhicules/clients, disponibilité, **statistiques & revenus**, **finances** (paiements, dépenses, maintenance, rentabilité) |
| **DISPATCHER** | **Dispatch des courses** : création, consultation des **candidats classés par score**, attribution (+ dérogations motivées), démarrage, achèvement, annulation |
| **USER** | **Réserver** et suivre uniquement **ses propres courses** ; **paiement en ligne** de ses courses (espèces, MVOLA, Orange Money — simulation) |

**Planning** (tous les rôles) : calendrier mensuel des courses + détection
automatique des **conflits** — même chauffeur ou même véhicule sur deux
courses qui se chevauchent (durées estimées par la règle d'attribution,
jamais par GPS).

**Cycle de vie** : `EN_ATTENTE → ASSIGNEE → EN_COURS → TERMINEE | ANNULEE`
(chaque transition est validée côté serveur, tracée dans l'historique avec auteur et horodatage).

**Attribution** : éligibilité stricte (permis valide, véhicule DISPONIBLE avec capacité suffisante,
aucun chevauchement de course) puis **classement par score pondéré configurable**
(DISTANCE, PICKUP_TIME, RECENT_RIDES, IDLE_TIME, LOAD_BALANCE, VEHICLE_MATCH).
Un choix différent du rang 1 exige un **motif de dérogation** conservé dans `assignment_candidates`.

---

## Prérequis

| Pour | Outils |
|---|---|
| **Développement** | **JDK 17+** (indispensable), **Node.js 22** (ou 20.19+) — *Maven n'est pas à installer : le projet inclut le **Maven Wrapper** (`mvnw`)* |
| **Production** | **Docker** + Docker Compose (facultatif) |
| IDE | **VS Code** + extensions *Extension Pack for Java* et *Angular Language Service* |

> Pas de Docker ni de PostgreSQL ? Aucun problème : le profil `dev` démarre sur **H2 en mémoire**
> avec les données de démonstration (voir ci-dessous).

---

## Déploiement sans Docker (recommandé)

> C'est le déploiement officiel du projet : **rien à installer d'autre**
> qu'un JDK 17+ et Node.js — pas de Docker, pas de PostgreSQL, pas de
> conteneur. La base est **H2 en mémoire** (profil `dev`) : les données
> démo sont rejouées à chaque démarrage (V1 → V7), l'état est toujours propre.

### 🚀 En UN SEUL lancement (le plus simple)

**Windows** : **double-clique sur [`demarrer.bat`](demarrer.bat)** à la racine —

- il vérifie Java, installe les dépendances du frontend si besoin (1ʳᵉ fois) ;
- il ouvre **2 fenêtres** : API Spring Boot (**8280**) + Application Angular (**4300**) ;
- il lance le navigateur sur **<http://localhost:4300>** automatiquement.

**Linux / macOS** :

```bash
chmod +x demarrer.sh        # une seule fois
./demarrer.sh
```

Même chose dans un seul terminal : vérifications Java/Node, dépendances
à la 1ʳᵉ exécution, puis API + UI en arrière-plan et ouverture du
navigateur ; **Ctrl+C arrête tout**.

**Dans VS Code** : *Terminal → Run Task… → « Demarrer Flotte-taxi (API 8280 + UI 4300) »*.
Pour arrêter : fermer les deux fenêtres de console (ou Ctrl+C pour le script).

### Alternative : lancement manuel (deux terminaux)

**Terminal 1 — API (base H2 en mémoire, port 8280) :**

```powershell
cd backend
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev    # Windows (PowerShell / CMD)
```

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev        # Linux / macOS
```

> Le **Maven Wrapper** télécharge Maven automatiquement au premier lancement
> (~9 Mo, une seule fois) — aucune installation de Maven nécessaire.
> Seul un **JDK 17+** doit être installé (`java -version` pour vérifier).

**Terminal 2 — Application (port 4300, proxy /api → 8280) :**

```bash
cd frontend
npm install
npm start
```

**Ouvrir <http://localhost:4300>** puis se connecter :

| Identifiant | Mot de passe | Rôle |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `manager` | `manager123` | MANAGER |
| `dispatcher` | `dispatcher123` | DISPATCHER |
| `user` | `user123` | USER |

- Swagger : <http://localhost:8280/swagger-ui/index.html>
- Données démo : 6 véhicules (assurance + visite technique datées), 8 chauffeurs
  (dont permis expiré, suspendu, sans véhicule…), 6 clients, **13 courses** de
  démonstration (décembre 2026, dont **1 conflit de planning visible**),
  paiements/dépenses/maintenance pré-remplis — idéales pour tester les filtres.

**Dans VS Code** : ouvrir le workspace **`Flotte-taxi.code-workspace`**
(racine + backend + frontend + documentation), puis lancer la tâche
**« Demarrer Flotte-taxi »** (ou double-clic sur `demarrer.bat`).

---

## Variante Docker (facultative)

> **Le projet ne dépend pas de Docker** — cette piste est optionnelle :
> elle remplace seulement la base H2 en mémoire par un **PostgreSQL
> persistant** (volume `pgdata`).

```bash
docker compose up --build
```

| Service | Adresse |
|---|---|
| Application Angular | <http://localhost:4300> |
| API + Swagger | <http://localhost:8280/swagger-ui/index.html> |
| PostgreSQL 17 | interne (volume `pgdata`) |

- Flyway crée automatiquement le schéma et les données démo (**V1 → V7**)
  au premier démarrage.
- Le frontend (nginx) transmet `/api/` au backend : **aucun CORS à configurer**.
- Variables utiles : copier [`.env.example`](.env.example) en `.env` puis
  définir `JWT_SECRET` (clé de signature des jetons, à changer en production
  réelle) ; PostgreSQL est accessible uniquement en interne.

---

## Tests

```powershell
cd backend
.\mvnw.cmd test   # Windows — ~50 tests d'intégration : sécurité/JWT, rôles 401/403/404,
                  # CRUD + validations, cycle de vie des courses, attribution,
                  # dérogations, revenus/paramètres, erreurs métier (409/400)
```

```bash
cd backend
./mvnw test      # Linux / macOS
```

```bash
cd frontend
npm test        # tests unitaires (Vitest)
npm run build   # vérifie la compilation TypeScript complète (production)
```

> Les migrations SQL sont rejouées à chaque démarrage du profil `dev` (H2 en mémoire)
> : l'état de test est toujours propre.

---

## API (extrait — détail dans Swagger)

Toutes les routes commencent par **`/api/v1`**.

| Domaine | Routes principales | Droits |
|---|---|---|
| Authentification | `POST /auth/login` · `POST /auth/refresh` · `POST /auth/logout` · `POST /auth/change-password` | public / connecté |
| Comptes | `GET|POST /users` · `PATCH /users/{id}` · `PATCH /users/{id}/password` | ADMIN |
| Chauffeurs | `GET /drivers` (recherche, filtres statut/permis/archivé, paginé) · `POST` · `PUT/{id}` · `DELETE/{id}` (archive) · `POST /{id}/restore` · `PATCH /{id}/status` | lecture : connecté · écriture : MANAGER/ADMIN |
| Véhicules | idem + `GET /vehicles/{id}/history` | idem |
| Clients | `GET /clients` · `POST` · `PUT/{id}` · `DELETE/{id}` (INACTIF) · `POST /{id}/restore` | idem |
| Courses | `GET /rides` (filtres statut/période/client/chauffeur) · `POST` · `GET /{id}` (fiche + historique) · `GET /{id}/candidates` · `POST /{id}/assign` · `/start` · `/complete` · `/cancel` | lecture : USER limité aux siennes · actions : DISPATCHER+ |
| Paiements | `GET /payments?status` · `POST` (course TERMINEE) · `PATCH /{id}/mark-paid` · `DELETE` (course non soldée) · `/settings/payments` (modes + supplément mobile money) | MANAGER/ADMIN · encaissement USER sur ses courses |
| Dépenses | `GET /expenses?vehicleId&category` · `POST` · `DELETE /{id}` | MANAGER/ADMIN |
| Maintenance | `GET /maintenance?vehicleId&status` · `POST` · `PATCH /{id}/start` · `PATCH /{id}/complete` · `DELETE` | MANAGER/ADMIN |
| Planning | `GET /planning/conflicts?from&to` (conflits chauffeur/véhicule) | tous rôles · USER : ses courses |
| Notifications | `GET /notifications` · `PATCH /{id}/read` · `POST /read-all` · badge de la barre supérieure (`EXPIRING_SOON`, `MAINTENANCE`) | tous connectés |
| Profil | `GET|PATCH /profile` · `POST /profile/password` | connecté |
| Disponibilité | `GET /fleet/availability` | tous connectés |
| Statistiques | `GET /statistics/revenue` · `/activity` · `/fleet` · `/profitability` (rentabilité par véhicule) | MANAGER/ADMIN |
| Paramètres | `GET|PUT /settings/scoring` (somme des poids = 1) · `GET|PUT /settings/finance` (commission ≤ 100 %) · `GET|PUT /settings/vehicles` · `GET|PUT /settings/payments` | ADMIN |

**Erreurs** : format constant `{ code, message, details, timestamp }` —
`BUSINESS_ERROR` (400), `UNAUTHORIZED` (401), `FORBIDDEN` (403), `NOT_FOUND` (404),
`DUPLICATE`/`INVALID_OPERATION` (409). Toutes les réponses d'erreur sont traduites
en français dans l'interface.

---

## Structure du projet

```
Flotte-taxi/
├── Flotte-taxi.code-workspace   → workspace VS Code (racine + backend + frontend + docs)
├── demarrer.bat                 → 🚀 Windows : lancement en UN clic (API 8280 + UI 4300)
├── demarrer.sh                  → 🚀 Linux/macOS : idem, un seul terminal, Ctrl+C pour arrêter
├── .env.example                 → variables Docker (JWT_SECRET, ports, PostgreSQL)
├── docker-compose.yml           → pile complète (PostgreSQL + API + Angular/nginx)
├── backend/
│   ├── mvnw · mvnw.cmd · .mvn/  → Maven Wrapper (aucun Maven à installer)
│   ├── Dockerfile               → image de production multi-étapes (Maven → JRE 17)
│   └── src/main/java/com/example/taxifleet/
│       ├── config/              → OpenAPI, CORS…
│       ├── controller/rest/     → contrôleurs REST
│       ├── dto/                 → request / response (records)
│       ├── entity/              → JPA + enums (RideStatus, DriverStatus…)
│       ├── exception/           → exceptions métier + GlobalExceptionHandler
│       ├── mapper/              → entité → DTO
│       ├── repository/          → Spring Data JPA (+ agrégats SQL)
│       ├── security/            → SecurityFilterChain, JWT, filtres
│       ├── service/ (+ impl/)   → règles métier (Ride, Assignment, Statistics…)
│       └── util/                → CurrentUser…
│   └── src/main/resources/
│       ├── application.yml      → profil PG (défaut) + profil dev (H2)
│       └── db/migration/        → V1__schema.sql · V2__demo_data.sql
│                                  · V3…V7 (CRUD enrichi, paramètres,
│                                    finances, conflit de planning)
├── frontend/
│   ├── Dockerfile · nginx.conf → build Angular + nginx (proxy /api)
│   └── src/app/
│       ├── core/                → modèles, AuthService, intercepteurs JWT/erreurs, guards
│       ├── layout/              → menu latéral (selon rôle) + barre supérieure
│       └── pages/               → login · dashboard · rides · drivers · vehicles
│                                  clients · availability · statistics · settings
│                                  payments · expenses · maintenance · planning
└── docs/CONCEPTION.md           → conception validée (architecture, modèle, écrans)
```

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
| 7 | Livraison : Docker Compose, README initial, vérifications | ✅ |
| 8 | Recherche/filtres, profils & mot de passe, notifications, assurance & visite technique | ✅ |
| 9 | Secteurs d'activité, statut du permis, paramètres véhicules (carburant, prix) | ✅ |
| 10 | Paiements (MVOLA, Orange Money, espèces, encaissement) + prix configurables | ✅ |
| 11 | Dépenses, maintenance (alertes) + rentabilité par véhicule | ✅ |
| 12 | Planning mensuel + détection des conflits chauffeur/véhicule | ✅ |
| 13 | Déploiement : Docker actualisé, `.env.example`, README à jour | ✅ |

---

## Choix techniques

- **Java 17** (demandé explicitement), Spring Boot **4.2**, **pas de Lombok**
  (getters/setters explicites pour la lisibilité pédagogique).
- **Pas de génération de code** : chaque fichier est lisible tel quel dans VS Code.
- Toute la **logique métier côté serveur** : montants, commissions, scores, droits,
  filtrage des courses USER — le navigateur n'est qu'une vitrine.
- `BigDecimal` + `NUMERIC(19,2)` pour l'argent ; arrondi **HALF_UP** à 2 décimales.
- Archivage **logique** (`archived`) pour chauffeurs/véhicules ; clients → `INACTIF`.
- Interfaces **100 % en français**, commentaires utiles, noms explicites.

---

## Dépannage

| Symptôme | Cause / solution |
|---|---|
| « Serveur injoignable » dans l'interface | Le backend (8280) n'est pas lancé — voir Terminal 1 |
| Erreur de port au démarrage du backend | Un autre service occupe 8280 : changez le port (voir plus bas) |
| `mvn` introuvable | **Pas de Maven requis** : utilisez `.\mvnw.cmd` (Windows) ou `./mvnw` — le wrapper télécharge Maven au 1ᵉʳ lancement |
| « java n'est pas reconnu » / `JAVA_HOME` | Il faut un **JDK 17+** : `winget install Microsoft.OpenJDK.17` (ou Eclipse Temurin 17), puis **redémarrer VS Code** |
| `ng: command not found` | `npm install` dans `frontend/` puis `npm start` |
| `Permission denied` sur `./demarrer.sh` | `chmod +x demarrer.sh` une seule fois |
| Les données semblent « réinitialisées » | Normal en profil `dev` : H2 est en mémoire, tout repart de V1 → V7 |
| Compilation du frontend en erreur de types | `npx ng build` dans `frontend/` pour afficher le détail |
