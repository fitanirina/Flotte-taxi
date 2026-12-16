# Conception — Gestion de flotte de taxis (Spring Boot + Angular)

> Document d'étape 1–2 (analyse + conception) du cahier des charges.
> **En attente de validation avant de générer le code.**

---

## 1. Résumé des besoins

Application web de gestion d'une flotte de taxis :

- **Backend** : Java + Spring Boot, API REST JSON uniquement (aucun rendu de pages HTML côté serveur).
- **Frontend** : Angular (SPA), interface en français.
- **Base** : PostgreSQL avec migrations versionnées (Flyway).
- **Sécurité** : Spring Security + JWT, 4 rôles (ADMIN, MANAGER, DISPATCHER, USER).
- **Cœur métier** : cycle complet d'une course (création → attribution automatique → démarrage → achèvement/annulation), éligibilité stricte des chauffeurs/véhicules, score d'attribution configurable, revenus et statistiques agrégés côté serveur.

---

## 2. Choix techniques et versions

| Élément | Choix | Justification |
|---|---|---|
| Java | **21** (cible `17` possible si besoin) | LTS, supporté par Spring Boot 4.2 (17 → 27) |
| Spring Boot | **4.2.0** (stable actuel, support OSS jusqu'en 12/2027) | Spring Boot 3.5 est EOL (06/2026), 4.0 EOL fin 12/2026 |
| Build backend | **Maven + Maven Wrapper** (`./mvnw`) | Extension Pack for Java de VS Code le reconnaît immédiatement |
| Base de données | **PostgreSQL 17** (docker-compose) | Recommandé par le cahier des charges |
| Migrations | **Flyway** (`spring-boot-starter-flyway` + `flyway-database-postgresql`) | Obligation de migrations versionnées |
| Sécurité | **Spring Security + JWT (jjwt 0.13.0)** | Access token 30 min + refresh token 7 jours (révocable) |
| Validation | Jakarta Validation (`spring-boot-starter-validation`) | Entrées API |
| Documentation API | **springdoc-openapi 3.2.1** (Swagger UI) | Compatible Spring Boot 4.2 |
| Tests | JUnit 5 + Mockito + MockMvc + **H2** (scope test) | Exécutables sans Docker |
| Frontend | **Angular 22** (standalone, strict) + **Angular Material 22** | Version stable courante, composants standalone |
| Graphiques | **ng2-charts 11 + chart.js 4** | Agrégations calculées par le backend |
| Devise / fuseau | **MGA (ariary)**, **Africa/Antananarivo** | Configurable en base |
| Sans Lombok | Getter/Setter explicites | Code plus lisible pour un étudiant, zéro "magie" |

---

## 3. Architecture globale

```
┌──────────────────────────────┐        ┌─────────────────────────────────────┐
│  Angular (SPA, port 4300)    │  HTTP  │  Spring Boot API REST (port 8180)   │
│  ─────────────────────────   │  JSON │  ─────────────────────────────────   │
│  core/      auth, guards,    │◄──────►│  controller/rest   ← requêtes       │
│             interceptors     │  /api/ │  service/impl      ← règles métier  │
│  shared/    tableaux, badges │  v1/   │  repository         ← SQL/JPA       │
│  layout/    menu, en-tête    │        │  dto/ request+response + mapper     │
│  features/  pages métier     │        │  security (JWT) + exception         │
│  models/    types TypeScript │        ├─────────────────────────────────────┤
└──────────────────────────────┘        │  PostgreSQL 17 (Flyway migrations)  │
                                        └─────────────────────────────────────┘
```

Règle absolue : Angular n'accède **jamais** directement à la base ; le backend est la source de vérité (tarifs, statuts, scores et autorisations toujours revérifiés côté serveur).

### 3.1 Arborescence du dépôt (adaptée VS Code)

```
Flotte-taxi/
├── Flotte-taxi.code-workspace   ← ouvrir ce fichier dans VS Code
├── backend/                     ← projet Maven (Java)
│   ├── pom.xml
│   ├── mvnw, mvnw.cmd
│   └── src/
│       ├── main/java/com/example/taxifleet/
│       │   ├── config/          (CORS, Jackson, OpenAPI)
│       │   ├── controller/rest/ (un contrôleur par ressource)
│       │   ├── dto/request/  dto/response/
│       │   ├── entity/
│       │   ├── repository/
│       │   ├── service/  service/impl/
│       │   ├── exception/
│       │   ├── mapper/
│       │   ├── security/        (JWT filter, services)
│       │   └── util/
│       ├── main/resources/
│       │   ├── application.yml
│       │   └── db/migration/    (V1__schema.sql, V2__demo_data.sql)
│       └── test/java/…          (tests unitaires + intégration)
├── frontend/                    ← projet Angular (CLI)
│   └── src/app/
│       ├── core/                (auth.service, guards, interceptor)
│       ├── shared/              (tableau, badges de statut, confirmation…)
│       ├── layout/              (sidenav, toolbar)
│       ├── features/            (dashboard, drivers, vehicles, clients,
│       │                         rides, dispatch, fleet, finance,
│       │                         statistics, admin)
│       ├── models/              (interfaces TypeScript)
│       └── app.routes.ts
├── docker-compose.yml           (PostgreSQL 17)
├── docs/                        (conception, API, données de démo)
└── README.md
```

Le fichier `.code-workspace` ouvre `backend/` + `frontend/` avec les extensions recommandées (Extension Pack for Java, Angular Language Service).

---

## 4. Modèle de données

### 4.1 Tables

| Table | Colonnes principales | Contraintes clés |
|---|---|---|
| **users** | username, password (BCrypt), full_name, email, role, enabled, refresh_token, refresh_token_expires_at, created_at | username UNIQUE ; role ∈ ADMIN/MANAGER/DISPATCHER/USER |
| **vehicles** | plate_number, brand, model, year, capacity, mileage, status, in_service_date, maintenance_notes, archived, created_at, updated_at | plate_number UNIQUE ; capacity > 0 ; status ∈ DISPONIBLE/EN_COURSE/MAINTENANCE/HORS_SERVICE |
| **drivers** | first_name, last_name, phone, address, license_number, license_expiry_date, hire_date, status, photo_url, **vehicle_id**, archived, created_at, updated_at | license_number UNIQUE ; **vehicle_id UNIQUE** (1 chauffeur ↔ 1 véhicule) ; status ∈ DISPONIBLE/EN_COURSE/EN_PAUSE/INDISPONIBLE/SUSPENDU |
| **vehicle_history** | vehicle_id, previous_status, new_status, mileage, note, changed_at, changed_by | historique des changements de statut et du kilométrage |
| **clients** | first_name, last_name, company_name, phone, email, address, status, created_at, updated_at | status ∈ ACTIF/INACTIF ; archivage logique |
| **rides** | reference, client_id, departure_address, destination_address, estimated_distance_km, scheduled_at, passengers, estimated_fare, final_fare, supplement, discount, commission_amount, driver_income, actual_distance_km, driver_id, vehicle_id, status, cancellation_reason, created_by, created_at, assigned_at, started_at, finished_at, cancelled_at | reference UNIQUE ; passengers > 0 ; montants **NUMERIC(19,2)** (jamais de flottants) ; status ∈ EN_ATTENTE/ASSIGNEE/EN_COURS/TERMINEE/ANNULEE |
| **ride_status_history** | ride_id, previous_status, new_status, comment, changed_at, changed_by | historique complet des transitions |
| **assignment_candidates** | ride_id, driver_id, vehicle_id, score, rank, explanation, selected, override, override_reason, created_by, created_at | journal des candidats classés + **dérogations** |
| **scoring_settings** | code, label, weight, description, updated_at, updated_by | code UNIQUE ; poids ∈ [0,1] ; **somme = 1.0 validée en service** |
| **finance_settings** | commission_type (PERCENTAGE/FIXED), commission_value, currency (MGA), timezone (Africa/Antananarivo), updated_at, updated_by | ligne unique |

### 4.2 Transitions d'une course

```
EN_ATTENTE ──assign──► ASSIGNEE ──start──► EN_COURS ──complete──► TERMINEE
    │                     │                   │
    └──────cancel──────────┴──────cancel───────┘──► ANNULEE (motif obligatoire)
```

- `start` uniquement depuis **ASSIGNEE** (jamais depuis TERMINEE/ANNULEE).
- `complete` uniquement depuis **EN_COURS** : heure réelle, kilométrage final, montant définitif, libération chauffeur+véhicule.
- `cancel` depuis EN_ATTENTE/ASSIGNEE/EN_COURS : motif **obligatoire**, auteur+date enregistrés, libération des ressources.
- Chaque opération est **atomique** (`@Transactional`), historique de statut écrit à chaque transition.

### 4.3 Règles d'éligibilité à l'attribution (côté serveur)

Un chauffeur est éligible à une course **si et seulement si** :

1. statut = **DISPONIBLE** (jamais SUSPENDU) ;
2. permis **valide à la date de la course** (license_expiry_date ≥ scheduled_at) ;
3. **aucune course qui chevauche** le créneau (statuts ASSIGNEE/EN_COURS) ;
4. véhicule associé **existe**, statut = DISPONIBLE (ni MAINTENANCE, ni HORS_SERVICE) ;
5. capacité du véhicule ≥ nombre de passagers ;
6. le véhicule n'est pas réservé par une autre attribution simultanée.

> **Définition du créneau** (hypothèse) : `[scheduled_at ; scheduled_at + durée estimée]`,
> durée = distance estimée / 30 km/h, avec 60 min par défaut si pas de distance.

### 4.4 Score d'attribution (configurable par l'ADMIN)

`score = Σ (poids_i × critère_normalisé_i)` sur les critères **disponibles**, poids renormalisés.

| Code critère | Poids par défaut | Sans GPS ? |
|---|---|---|
| DISTANCE (au point de départ) | 0.30 | ignoré (pas de GPS = pas de position inventée) |
| PICKUP_TIME (temps de rejoindre) | 0.20 | ignoré sans GPS |
| RECENT_RIDES (courses ces 7 derniers jours, moins = mieux) | 0.15 | toujours disponible |
| IDLE_TIME (temps depuis la dernière course, plus = mieux) | 0.15 | toujours disponible |
| LOAD_BALANCE (équilibre de charge) | 0.10 | toujours disponible |
| VEHICLE_MATCH (adéquation véhicule/passagers) | 0.10 | toujours disponible |

- L'API retourne les candidats **classés, score et explication lisible** (`GET /rides/{id}/candidates`).
- L'interface propose le meilleur candidat ; un utilisateur autorisé peut choisir un autre candidat éligible → **dérogation journalisée** (table `assignment_candidates`).
- **Prévention des conflits** : une seule attribution active par course, pas de chevauchement chauffeur/véhicule — vérifié **dans la transaction** (verrouillage pessimiste ciblé sur les lignes de course + contraintes d'unicité).

### 4.5 Règles financières

- Chiffre d'affaires = somme des courses **TERMINEE** uniquement.
- À l'achèvement : `commission_amount` et `driver_income` calculés et **stockés** (BigDecimal/NUMERIC) selon `finance_settings` (pourcentage ou montant fixe).
- Revenus par course / chauffeur / véhicule, totaux jour/semaine/mois, revenu moyen — agrégats calculés par le **backend** (requêtes JPQL).

---

## 5. Rôles et autorisations

| Rôle | Droits principaux |
|---|---|
| **ADMIN** | comptes & rôles, paramètres (scoring, finance) |
| **MANAGER** | CRUD chauffeurs/véhicules/clients, courses, rapports, statistiques |
| **DISPATCHER** | création/consultation des courses, disponibilités, attribution |
| **USER** | création d'une demande de course, consultation de **ses** courses |

- Spring Security : `@PreAuthorize` sur les contrôleurs, contrôle d'appartenance pour USER.
- Angular : guards par rôle + masquage des boutons interdits — mais le **backend reste le juge** (403 sinon).
- Mots de passe : **BCrypt**.

---

## 6. API REST (`/api/v1`)

| Domaine | Routes |
|---|---|
| Auth | `POST /auth/login`, `POST /auth/refresh`, `POST /auth/logout`, `POST /auth/change-password` |
| Chauffeurs | `GET/POST /drivers`, `GET/PUT /drivers/{id}`, `DELETE /drivers/{id}` (archivage), `PATCH /drivers/{id}/status` |
| Véhicules | `GET/POST /vehicles`, `GET/PUT /vehicles/{id}`, `DELETE /vehicles/{id}`, `PATCH /vehicles/{id}/status`, `GET /vehicles/{id}/history` |
| Clients | `GET/POST /clients`, `GET/PUT /clients/{id}`, `GET /clients/{id}/rides` |
| Courses | `GET/POST /rides`, `GET /rides/{id}`, `POST /rides/{id}/assign|start|complete|cancel`, `GET /rides/{id}/candidates` |
| Disponibilité | `GET /fleet/availability` |
| Statistiques | `GET /statistics/revenue`, `GET /statistics/activity`, `GET /statistics/fleet` |
| Administration | `GET/POST /users`, `PATCH /users/{id}`, `GET/PUT /settings/scoring`, `GET/PUT /settings/finance` |

- Listes : pagination `page,size,sort` + filtres (statut, recherche…) **côté serveur** → réponse `{ content, page, size, totalElements, totalPages }`.
- Codes HTTP : 200 / 201 (+Location) / 204 / 400 / 401 / 403 / 404 / 409.
- Erreurs centralisées (`@RestControllerAdvice`) au format :
  `{ timestamp, status, code, message, path, details? }` — jamais de traces SQL.
- Swagger UI : `/swagger-ui/index.html`.

---

## 7. Écrans Angular (interface en français)

| # | Écran | Route | Contenu |
|---|---|---|---|
| 1 | Connexion | `/login` | formulaire, erreurs, redirection selon le rôle |
| 2 | Tableau de bord | `/dashboard` | KPI, graphiques, filtre de période |
| 3 | Chauffeurs | `/chauffeurs` (+ `/:id`) | liste, recherche, filtres, badge permis expiré, fiche, formulaire (dialog) |
| 4 | Véhicules | `/vehicules` (+ `/:id`) | liste, disponibilité, maintenance, formulaire, historique |
| 5 | Clients | `/clients` (+ `/:id`) | liste, recherche, fiche + historique de courses |
| 6 | Courses | `/courses`, `/courses/nouveau`, `/courses/:id` | tableau filtrable, création, détail + historique des statuts |
| 7 | Attribution | `/courses/:id/attribution` | candidats classés, score + explication, choix, confirmation |
| 8 | Disponibilité | `/disponibilite` | vue synthétique chauffeurs + véhicules, bouton actualiser |
| 9 | Revenus | `/revenus` | tableaux/graphiques par période, chauffeur, véhicule |
| 10 | Statistiques | `/statistiques` | indicateurs détaillés + filtres |
| 11 | Administration | `/administration` | utilisateurs, rôles, paramètres scoring & finance (ADMIN) |

Comportements : erreurs de formulaire près des champs, confirmations Material pour les actions sensibles, notifications (snackbar), tableaux paginés/triés/filtrés **côté serveur**, états vide/chargement/erreur.

---

## 8. Hypothèses retenues (à défaut de précision)

1. **Véhicule associé** : chaque chauffeur a au plus un véhicule (contrainte d'unicité) — c'est ce véhicule qui part dans l'attribution.
2. **Pas de GPS** en v1 : les critères distance/ETA sont ignorés, les poids restants sont renormalisés (aucune position inventée).
3. **USER** crée des demandes de course et ne voit que celles qu'il a créées.
4. **JWT** : access 30 min + refresh 7 jours révocable ; stockés côté Angular dans `localStorage` (choix assumé pour un projet étudiant), interceptor d'ajout du header + refresh sur 401.
5. **Archivage logique** (pas de suppression physique) pour chauffeurs, véhicules et clients.
6. **Annulation** possible tant que la course n'est pas TERMINÉE/ANNULÉE, avec motif obligatoire.
7. Formulaires : **dialogs** pour chauffeurs/véhicules/clients/utilisateurs, **page dédiée** pour la création de course (formulaire plus long).
8. **Données de démo** : migration Flyway `V2` + 4 comptes documentés (admin/admin123, manager/manager123, dispatcher/dispatcher123, user/user123), mot de passe modifiable via `/auth/change-password`.

---

## 9. Plan de développement par lots (validation après chaque lot)

| Lot | Contenu |
|---|---|
| **1 — Socle backend** | Projet Maven, `application.yml`, schéma Flyway + données de démo, sécurité JWT + auth, gestion d'erreurs, Swagger, comptes utilisateurs |
| **2 — Modules CRUD** | Chauffeurs, véhicules, clients (recherche, filtres, pagination, historique) + tests |
| **3 — Courses & attribution** | Cycle de vie complet, éligibilité, scoring, dérogations, transactions + tests des règles métier |
| **4 — Statistiques & revenus** | Agrégats, paramètres (scoring/finance), tests d'intégration |
| **5 — Socle frontend** | `ng new`, Material, layout, auth (login/guards/interceptor), dashboard |
| **6 — Features frontend** | Chauffeurs, véhicules, clients, courses, attribution, disponibilité |
| **7 — Frontend avancé & livraison** | Revenus, statistiques, administration, intégration CORS/erreurs, README, docker-compose, documentation API |

**Vérifications possibles dans cet environnement** : le frontend Angular est installable et compilable ici (npm) ; le backend Java sera livré code-commenté avec les commandes `./mvnw …` à exécuter dans VS Code (l'environnement de build Java n'est pas disponible dans ce bac à sable).

## Lot 8 — Identité FLOTTA, données Madagascar, types & paiements

**Base de données**
- `V3__flotta_lot8.sql` (nouvelle migration ; V1/V2 jamais modifiées) :
  - colonnes `rides.ride_type` (NOT NULL, défaut `COURSE_IMMEDIATE`),
    `rides.payment_method`, `rides.payment_operator` ;
  - noms des comptes et chauffeurs malgaches (prénoms MG, noms conservés
    pour la recherche `rakoto`), téléphones au format `+261 …` ;
  - immatriculations format démo MG (`1234 TB`… `2345 JK`), modèles du
    marché (Toyota Vitz, Nissan March…) ;
  - tarifs alignés sur l'échelle 5 000 → 100 000 Ar (commission 10 % et
    revenus recalculés), type de course et paiements des courses terminées.

**Backend (Java 17, sans Lombok)**
- Enums `RideType`, `PaymentMethod`, `MobileMoneyOperator` (entité).
- `Ride` : +3 champs persistés ; `RideResponse` : +3 champs ; mapper à jour.
- `CreateRideRequest.rideType` (facultatif → `COURSE_IMMEDIATE`) ;
  `CompleteRideRequest.paymentMethod/paymentOperator` — règle : Mobile Money
  exige un opérateur (`BusinessException` sinon), opérateur sans
  `MOBILE_MONEY` refusé. Aucune transaction externe n'est simulée.
- `GET /rides?rideType=` filtre côté serveur (spécification).
- `UserResponse` : +`firstName`/`lastName` (découpés du nom complet).
- Tests adaptés aux nouvelles plaques (`1234 TB`, `4567 AB`) — les plaques
  de test `TX-900/901` restent propres aux tests.

**Frontend (Angular + Material)**
- Marque FLOTTA : `public/logo-flotta.svg`, titre, favicon, police Inter ;
  palette bleu nuit `#17324D` / anthracite `#21262E` / blanc cassé
  (variables `--mat-sys-*` après `mat.theme`), radius 6 px.
- Layout : sidebar réductible (mémorisée `localStorage`), topbar avec
  **recherche globale** (4 endpoints `q=`, filtrée par rôle, debounce
  300 ms), **cloche d'alertes réelles** (courses en attente, permis à
  renouveler, véhicules en maintenance), **menu profil** (identité réelle,
  changement de mot de passe `POST /auth/password`, déconnexion).
- Page **Mon profil** (`/profile`).
- Courses : filtre + colonne **Type**, création avec sélecteur de type,
  fiche avec type/paiement, achèvement avec mode de paiement + opérateur
  Mobile Money (liste MVola / Orange Money / Airtel Money).
- Navigation : 8 entrées d'origine conservées (aucune fonctionnalité
  supprimée), rôles alignés sur les guards de routes.

## Lot 9 — Fiches chauffeurs / véhicules / clients enrichies

**Base de données — `V4__flotta_lot9.sql`** (colonnes facultatives, V1–V3 jamais modifiées)
- `drivers.sector` (secteur d'intervention — quartiers de Tana, **pas de GPS**),
  `drivers.license_category` (B/C/D) ;
- `vehicles.fuel_type` (enum `FuelType` + CHECK : ESSENCE/DIESEL/HYBRIDE/ELECTRIQUE),
  `vehicles.color`, `vehicles.insurance_expiry`, `vehicles.inspection_expiry` ;
- `clients.sector`, `clients.notes` ;
- données réalistes :8 secteurs (Analakely, Ankorondrano, Ivato…), couleurs et
  carburants des6 véhicules, échéances assurance/visite technique, secteurs
  et remarques des6 clients (ex. « Réservations groupe » pour l'Hôtel Baobab).

**Backend**
- Entités, requêtes (Create/Update), réponses et mappers enrichis ;
  services : création/mise à jour prennent en compte les nouveaux champs
  (mise à jour partielle : `null` = inchangé, comme les champs existants).
- `GET /api/v1/rides?vehicleId=` : nouveau filtre (historique des courses
  d'un véhicule), avec `driverId`/`clientId` déjà disponibles.

**Frontend**
- Formulaires : chauffeur + **secteur** et **catégorie de permis** ;
  véhicule + **carburant, couleur, échéance assurance, échéance visite
  technique** ; client + **secteur** et **remarques**.
- Listes : secteur sous le nom (chauffeurs/clients), couleur·carburant sous
  le véhicule, colonne **Assurance / visite** (dates passées en rouge),
  bouton **« Historique des courses »** (icône route) sur les3 listes →
  `/rides?driverId=|clientId=|vehicleId=` avec bannière « Historique : … »
  et bouton « Tout afficher ».
- Aucune fonctionnalité supprimée ; champs tous facultatifs → tests inchangés.

## Lot 10 — Tarification, paiements, commissions

**Base — `V5__flotta_lot10.sql`**
- `pricing_settings` (ligne unique id=1) : frais de prise en charge 1 500 Ar,
  prix au kilomètre 900 Ar, tarif minimum 3 000 Ar, supplément aéroport
  5 000 Ar (modifiables par l'ADMIN) ;
- `payments` : enregistrements **manuels** de paiements reçus (course,
  montant > 0, mode, opérateur Mobile Money, référence saisie, date,
  remarques, enregistré par) — **aucune transaction externe n'est
  effectuée ni simulée** — +3 enregistrements de démonstration.

**Backend**
- `PricingSetting` + `GET /api/v1/pricing` et `GET /api/v1/pricing/estimate`
  (tous rôles connectés) : `max(base + km × prix/km + supplément aéroport,
  minimum)` arrondi côté serveur ;
- `GET/PUT /api/v1/settings/pricing` (ADMIN) ;
- `PaymentService`/`PaymentController` : `GET /api/v1/payments?rideId=&method=`,
  `POST /api/v1/payments` (ADMIN/MANAGER/DISPATCHER) — Mobile Money exige
  un opérateur (règle déjà posée au lot 8) ;
- `GET /api/v1/statistics/commissions?from=&to=` : total, ventilation par
  chauffeur et par mois (courses TERMINEE, calcul serveur).

**Frontend**
- Page **Paiements** (`/payments`, nav + rôle DISPATCH) : liste filtrable +
  dialogue d'enregistrement (course, montant, mode, opérateur, référence,
  date, remarques) ;
- Fiche course (rôles opérationnels) : bouton **« Enregistrer un
  paiement »** (course pré-remplie), encart **Encaissé** + liste des
  paiements dans « Montants » ;
- Paramètres : carte **« Grille tarifaire »** (4 montants, ADMIN) ;
- Création de course : bouton **« Calculer avec la grille »** (icône
  calculate, actif dès une distance saisie) qui remplit le tarif estimé ;
- Statistiques : carte **« Commissions »** (total, par chauffeur, par mois).

## Lot 11 — Dépenses, maintenance, rentabilité

**Base — `V6__flotta_lot11.sql`**
- `expenses` : dépenses d'exploitation (catégories CARBURANT / ENTRETIEN /
  REPARATION / ASSURANCE / TAXES / AUTRE), liées à un véhicule ou
  **générales** (vehicle_id null), montant > 0, date + description +
  saisissant — +8 dépenses de démonstration (pleins, vidange, assurance,
  amortisseurs, droits de circulation) ;
- `maintenance_tasks` : plan de maintenance (types VIDANGE, PNEUS,
  FREINAGE, CLIMATISATION, VISITE_TECHNIQUE, ASSURANCE, AUTRE ;
  statuts PLANIFIEE → EN_COURS → TERMINEE, coût réel à l'achèvement) —
  +4 interventions de démo dont1 en retard et1 terminée avec coût.

**Backend**
- `ExpenseController` : `GET /api/v1/expenses?vehicleId=&category=`,
  `POST`, `DELETE /{id}` (ADMIN/MANAGER) ;
- `MaintenanceController` : `GET /api/v1/maintenance?vehicleId=&status=`,
  `POST` (planifier), `PATCH /{id}/start`, `PATCH /{id}/complete`
  (date + coût réels), `DELETE /{id}` (interventions non terminées) ;
- `GET /api/v1/statistics/profitability?from=&to=` : par véhicule —
  recettes des courses terminées − dépenses liées ; totaux incluant les
  dépenses générales ; marge calculée côté serveur.

**Frontend**
- Pages **Dépenses** et **Maintenance** (nav + routes, rôles ADMIN/MANAGER) :
  listes filtrables (véhicule / catégorie / statut), dialogues de saisie ;
  maintenance avec actions Démarrer / Terminer (date + coût) / Annuler,
  pastilles colorées et **date en retard en rouge** ;
- Statistiques : carte **« Rentabilité par véhicule »** (CA, dépenses,
  marge — marge négative en rouge + total CA − dépenses).

## Lot 12 — Planning + conflits

**Base — `V7__flotta_lot12.sql`** (aucune modification de schéma : les
conflits sont calculés à partir des courses existantes)
- Conflit de démonstration : `C-2026-000013` (11/12 15:45, ANALAKELY →
  ISORAKA) partage chauffeur **et** véhicule avec `C-2026-000006`
  (15:30 → fin estimée 16:00) → chevauchement **BOTH de15 minutes**,
  visible dès l'ouverture de la page Planning.

**Backend**
- `GET /api/v1/planning/conflicts?from=&to=` (tous rôles ; un USER ne
  voit que les conflits de ses courses) : paires de courses
  `ASSIGNEE`/`EN_COURS` qui se chevauchent sur le même chauffeur et/ou
  le même véhicule.
- Règle de durée **identique à l'attribution** (`AssignmentServiceImpl`) :
  distance ×2 min (30 km/h), minimum30 min,60 min si distance inconnue —
  **aucun GPS** ; la durée affichée est une estimation de planification,
  jamais une mesure réelle.

**Frontend — page `/planning` (nav « Planning », tous les rôles)**
- Calendrier mensuel (lundi en premier, mois précédent/suivant,
  « Aujourd'hui ») : créneaux colorés par statut, cliquables vers la
  fiche course ; jour courant encadré.
- Panneau **« Conflits de planning »** (fond rouge, au-dessus du
  calendrier) : type (chauffeur / véhicule / les deux), fenêtre de
  chevauchement en minutes, les deux courses cliquables.
- Données réelles via `GET /rides?from=&to=` (même période) + endpoint
  de conflits ;(USER : filtré côté serveur).

## Lot 13 — Déploiement & documentation

- **`.env.example`** (nouveau) : `JWT_SECRET`, variables PostgreSQL et
  ports publiés — tous câblés dans `docker-compose.yml` avec valeurs par
  défaut (`${VAR:-défaut}`), copier en `.env` avant production réelle.
- **`docker-compose.yml`** actualisé : variables paramétrables
  (base, utilisateur, mot de passe, ports 8180/4300), healthcheck
  PostgreSQL, commentaire des migrations **V1 → V7**.
- **`README.md`** à jour : rôles enrichis (paiements USER, finances
  MANAGER, planning conflits), données démo (13 courses, dont un conflit),
  table d'API complétée (paiements, dépenses, maintenance, planning,
  notifications, profil, rentabilité, mots de passe), arborescence
  (V3…V7, pages payments/expenses/maintenance/planning), tableau
  d'avancement **Lots 1–13**, section Docker (`.env.example`).
- **`backend/Dockerfile`** (Maven → JRE 17 multi-étapes) et
  **`frontend/Dockerfile`** (Node 22 → nginx avec proxy `/api` +
  Swagger) inchangés : conformes depuis le Lot 7.

### Déploiement final sans Docker (demande explicite)

- **`demarrer.sh`** (nouveau, Linux/macOS) : équivalent exact de
  `demarrer.bat` — vérifie Java 17+/Node, installe les dépendances à la
  1ʳᵉ exécution, lance l'API (profil `dev`, H2 en mémoire) et l'UI
  (:4300), ouvre le navigateur, **Ctrl+C arrête tout**.
- **README** restructuré : « Déploiement sans Docker (recommandé) »
  devient la section principale (aucune installation d'autre qu'un JDK
  et Node, données démo rejouées V1 → V7 à chaque démarrage) ;
  **Docker est relégué en « Variante facultative »** (PostgreSQL
  persistant), le projet ne dépendant pas de conteneurs.
