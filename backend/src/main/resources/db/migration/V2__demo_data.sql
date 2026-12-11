-- =====================================================================
-- V2 : données de démonstration
-- Comptes de test (documentés dans le README) :
--   admin / admin123          → ADMIN
--   manager / manager123      → MANAGER
--   dispatcher / dispatcher123→ DISPATCHER
--   user / user123            → USER
-- (mots de passe hachés avec BCrypt)
-- =====================================================================

-- Comptes --------------------------------------------------------------
INSERT INTO users (username, password, full_name, email, role, enabled) VALUES
  ('admin',     '$2b$10$PjB1voNhJRAq7N5o45p2w.rf.Tk0CnW4LM9LYUNF1qS7PjY5xHW0C', 'Administrateur Système', 'admin@flotte-taxi.mg',     'ADMIN',      TRUE),
  ('manager',   '$2b$10$9BmdiVFKgl1jy4KTIEVNVe9t2mQc3iu78J6dUY1Tcu44o.eMTnr/C', 'Manager de la Flotte',   'manager@flotte-taxi.mg',   'MANAGER',    TRUE),
  ('dispatcher','$2b$10$4q1PS5DskY/Dt9NdH/wRF.vdPSvRFVDfF3ccfwJnJtwCUAyo9cchy', 'Opérateur de Dispatch',  'dispatch@flotte-taxi.mg',  'DISPATCHER', TRUE),
  ('user',      '$2b$10$xskT9m6bzosB6iDDgrcX.ea6d2HuoqlmrBQ24T/5zbRMQNBC4q2m2', 'Client de Test',         'client@test.mg',           'USER',       TRUE);

-- Paramètres de l'algorithme d'attribution (somme = 1.0) --------------
INSERT INTO scoring_settings (code, label, weight, description) VALUES
  ('DISTANCE',      'Distance au point de départ',  0.3000, 'Proximité du chauffeur avec le point de départ (si GPS disponible)'),
  ('PICKUP_TIME',   'Temps de rejoindre le client', 0.2000, 'Temps estimé pour rejoindre le client (si GPS disponible)'),
  ('RECENT_RIDES',  'Courses récentes (7 jours)',   0.1500, 'Moins de courses récemment = meilleur score'),
  ('IDLE_TIME',     'Temps depuis la dernière course', 0.1500, 'Plus le chauffeur attend, meilleur est le score'),
  ('LOAD_BALANCE',  'Équilibre de charge',          0.1000, 'Répartition équilibrée du nombre de courses du jour'),
  ('VEHICLE_MATCH', 'Adéquation du véhicule',       0.1000, 'Capacité du véhicule adaptée au nombre de passagers');

-- Paramètres financiers (ligne unique) --------------------------------
INSERT INTO finance_settings (id, commission_type, commission_value, currency, timezone) VALUES
  (1, 'PERCENTAGE', 10.00, 'MGA', 'Africa/Antananarivo');

-- Véhicules ------------------------------------------------------------
INSERT INTO vehicles (plate_number, brand, model, model_year, capacity, mileage, status, in_service_date, maintenance_notes, created_at) VALUES
  ('TX-101', 'Toyota',   'Corolla', 2021, 4, 45230.00, 'DISPONIBLE',  DATE '2021-03-15', NULL,                   TIMESTAMP '2026-11-01 08:00:00'),
  ('TX-102', 'Hyundai',  'Accent',  2020, 4, 68900.00, 'DISPONIBLE',  DATE '2020-06-01', NULL,                   TIMESTAMP '2026-11-01 08:00:00'),
  ('TX-103', 'Kia',      'Rio',     2022, 4, 31500.00, 'EN_COURSE',   DATE '2022-01-10', NULL,                   TIMESTAMP '2026-11-01 08:00:00'),
  ('TX-104', 'Dacia',    'Logan',   2019, 4, 92400.00, 'MAINTENANCE', DATE '2019-05-20', 'Vidange et plaquettes de frein', TIMESTAMP '2026-11-01 08:00:00'),
  ('TX-105', 'Toyota',   'RAV4',    2023, 7, 18700.00, 'DISPONIBLE',  DATE '2023-04-02', NULL,                   TIMESTAMP '2026-11-01 08:00:00'),
  ('TX-106', 'Nissan',   'Almera',  2018, 4, 115300.00,'HORS_SERVICE',DATE '2018-02-14', 'Vieux véhicule, à remplacer', TIMESTAMP '2026-11-01 08:00:00');

-- Chauffeurs -----------------------------------------------------------
-- d3 a un permis EXPIRÉ (2026-01-31) : jamais proposé malgré DISPONIBLE
-- d7 est DISPONIBLE mais sans véhicule associé : jamais proposé
INSERT INTO drivers (first_name, last_name, phone, address, license_number, license_expiry_date, hire_date, status, vehicle_id, created_at) VALUES
  ('Jean',      'Rakoto',          '0341234567', 'Lot II M 12 Antananarivo', 'B-123456', DATE '2027-05-10', DATE '2020-01-15', 'DISPONIBLE',   (SELECT id FROM vehicles WHERE plate_number = 'TX-101'), TIMESTAMP '2026-11-01 08:10:00'),
  ('Marie',     'Rasoanaivo',      '0342345678', 'Ambohijatovo Antananarivo','B-234567', DATE '2026-12-31', DATE '2021-03-01', 'DISPONIBLE',   (SELECT id FROM vehicles WHERE plate_number = 'TX-102'), TIMESTAMP '2026-11-01 08:10:00'),
  ('Paul',      'Andry',           '0343456788', NULL,                      'B-345678', DATE '2026-01-31', DATE '2019-07-10', 'DISPONIBLE',   (SELECT id FROM vehicles WHERE plate_number = 'TX-105'), TIMESTAMP '2026-11-01 08:10:00'),
  ('Hery',      'Fara',            '0344567890', 'Andoharanofotsy Antananarivo','B-456789', DATE '2028-02-20', DATE '2022-05-05', 'EN_PAUSE',   (SELECT id FROM vehicles WHERE plate_number = 'TX-104'), TIMESTAMP '2026-11-01 08:10:00'),
  ('Hanta',     'Rasoa',           '0345678901', NULL,                      'B-567890', DATE '2027-11-30', DATE '2021-09-12', 'SUSPENDU',     NULL, TIMESTAMP '2026-11-01 08:10:00'),
  ('Mamy',      'Rakotoarisoa',    '0346789012', NULL,                      'B-678901', DATE '2028-06-15', DATE '2020-11-01', 'INDISPONIBLE', NULL, TIMESTAMP '2026-11-01 08:10:00'),
  ('Eric',      'Rafanoharana',    '0347890123', 'Ambohipo Antananarivo',   'B-789012', DATE '2027-03-08', DATE '2023-02-20', 'DISPONIBLE',   NULL, TIMESTAMP '2026-11-01 08:10:00'),
  ('Sarah',     'Toky',            '0348901234', 'Ivandry Antananarivo',    'B-890123', DATE '2027-04-19', DATE '2024-04-01', 'EN_COURSE',    (SELECT id FROM vehicles WHERE plate_number = 'TX-103'), TIMESTAMP '2026-11-01 08:10:00');

-- Clients --------------------------------------------------------------
INSERT INTO clients (first_name, last_name, company_name, phone, email, address, status, created_at) VALUES
  ('Hery',   'Rakoto',   NULL,                       '0341112222', 'hery.rakoto@mail.mg',  'Analakely Antananarivo',    'ACTIF', TIMESTAMP '2026-11-05 09:00:00'),
  ('Sova',   'Rabenja',  NULL,                       '0342223333', NULL,                    'Behoririka Antananarivo',   'ACTIF', TIMESTAMP '2026-11-05 09:00:00'),
  ('Andriampianina', 'Tojo', NULL,                    '0344445555', NULL,                    'Ambohijatovo Antananarivo', 'ACTIF', TIMESTAMP '2026-11-08 10:00:00'),
  ('Fanja',  'Rasolosolo', NULL,                      '0346667777', 'fanja.r@mail.mg',       'Andraharo Antananarivo',    'ACTIF', TIMESTAMP '2026-11-12 11:00:00'),
  (NULL,      NULL,       'ETS Madagascar Express',    '0343334444', 'contact@madagascar-express.mg', 'Lot II B 45 Antananarivo', 'ACTIF', TIMESTAMP '2026-11-15 08:30:00'),
  (NULL,      NULL,       'Hôtel Baobab Antananarivo','0345556666', 'reservation@baobab-hotel.mg',   'Rue du Bois Antananarivo', 'ACTIF', TIMESTAMP '2026-11-18 08:30:00');

-- Historique des véhicules --------------------------------------------
INSERT INTO vehicle_history (vehicle_id, previous_status, new_status, mileage, note, changed_at, changed_by) VALUES
  ((SELECT id FROM vehicles WHERE plate_number = 'TX-104'), 'DISPONIBLE', 'MAINTENANCE', 92400.00,  'Mise en maintenance : vidange et plaquettes', TIMESTAMP '2026-12-02 08:00:00', 'manager'),
  ((SELECT id FROM vehicles WHERE plate_number = 'TX-106'), 'DISPONIBLE', 'HORS_SERVICE', 115300.00,'Véhicule retiré de la circulation',           TIMESTAMP '2026-11-20 10:00:00', 'manager'),
  ((SELECT id FROM vehicles WHERE plate_number = 'TX-103'), 'DISPONIBLE', 'EN_COURSE',    31500.00,  'Début de course C-2026-000005',              TIMESTAMP '2026-12-11 09:02:00', 'dispatcher'),
  ((SELECT id FROM vehicles WHERE plate_number = 'TX-101'), 'EN_COURSE',  'DISPONIBLE',   45230.00,  'Fin de course C-2026-000001',                TIMESTAMP '2026-12-01 09:12:00', 'dispatcher'),
  ((SELECT id FROM vehicles WHERE plate_number = 'TX-102'), 'EN_COURSE',  'DISPONIBLE',   68900.00,  'Fin de course C-2026-000010',                TIMESTAMP '2026-12-08 07:48:00', 'dispatcher');

-- Courses --------------------------------------------------------------
INSERT INTO rides (reference, client_id, departure_address, destination_address, estimated_distance_km, scheduled_at, passengers, estimated_fare, final_fare, supplement, discount, commission_amount, driver_income, actual_distance_km, driver_id, vehicle_id, status, cancellation_reason, created_by, created_at, assigned_at, started_at, finished_at, cancelled_at) VALUES
  ('C-2026-000001', (SELECT id FROM clients WHERE phone = '0341112222'), 'Antananarivo, Analakely',   'Antananarivo, Ivandry',      12.50, TIMESTAMP '2026-12-01 08:30:00', 2, 25000.00, 27000.00, 2000.00, 0.00, 2700.00, 24300.00, 13.00, (SELECT id FROM drivers WHERE license_number = 'B-123456'), (SELECT id FROM vehicles WHERE plate_number = 'TX-101'), 'TERMINEE', NULL, (SELECT id FROM users WHERE username = 'dispatcher'), TIMESTAMP '2026-11-30 17:00:00', TIMESTAMP '2026-12-01 07:50:00', TIMESTAMP '2026-12-01 08:31:00', TIMESTAMP '2026-12-01 09:12:00', NULL),
  ('C-2026-000002', (SELECT id FROM clients WHERE phone = '0343334444'), 'Antananarivo, Ivandry',     'Aéroport Ivato',            25.00, TIMESTAMP '2026-12-03 14:00:00', 3, 50000.00, 52000.00, 0.00, 0.00, 5200.00, 46800.00, 25.50, (SELECT id FROM drivers WHERE license_number = 'B-234567'), (SELECT id FROM vehicles WHERE plate_number = 'TX-102'), 'TERMINEE', NULL, (SELECT id FROM users WHERE username = 'dispatcher'), TIMESTAMP '2026-12-02 16:00:00', TIMESTAMP '2026-12-03 13:10:00', TIMESTAMP '2026-12-03 14:02:00', TIMESTAMP '2026-12-03 15:05:00', NULL),
  ('C-2026-000003', (SELECT id FROM clients WHERE phone = '0342223333'), 'Antananarivo, Behoririka',  'Antananarivo, Ambohipo',     8.20, TIMESTAMP '2026-12-05 18:15:00', 1, 18000.00, 18000.00, 0.00, 0.00, 1800.00, 16200.00, 8.50,  (SELECT id FROM drivers WHERE license_number = 'B-123456'), (SELECT id FROM vehicles WHERE plate_number = 'TX-101'), 'TERMINEE', NULL, (SELECT id FROM users WHERE username = 'dispatcher'), TIMESTAMP '2026-12-05 10:00:00', TIMESTAMP '2026-12-05 17:30:00', TIMESTAMP '2026-12-05 18:16:00', TIMESTAMP '2026-12-05 18:48:00', NULL),
  ('C-2026-000004', (SELECT id FROM clients WHERE phone = '0344445555'), 'Antananarivo, Ambohijatovo','Antananarivo, Andoharanofotsy', 10.00, TIMESTAMP '2026-12-06 10:00:00', 1, 22000.00, NULL, 0.00, 0.00, NULL, NULL, NULL, NULL, NULL, 'ANNULEE', 'Client injoignable au téléphone', (SELECT id FROM users WHERE username = 'dispatcher'), TIMESTAMP '2026-12-05 16:20:00', NULL, NULL, NULL, TIMESTAMP '2026-12-06 09:40:00'),
  ('C-2026-000005', (SELECT id FROM clients WHERE phone = '0345556666'), 'Antananarivo, Rue du Bois', 'Antananarivo, Ambatobe',    18.40, TIMESTAMP '2026-12-11 09:00:00', 4, 38000.00, NULL, 0.00, 0.00, NULL, NULL, NULL, (SELECT id FROM drivers WHERE license_number = 'B-890123'), (SELECT id FROM vehicles WHERE plate_number = 'TX-103'), 'EN_COURS', NULL, (SELECT id FROM users WHERE username = 'dispatcher'), TIMESTAMP '2026-12-10 18:05:00', TIMESTAMP '2026-12-11 08:10:00', TIMESTAMP '2026-12-11 09:02:00', NULL, NULL),
  ('C-2026-000006', (SELECT id FROM clients WHERE phone = '0346667777'), 'Antananarivo, Andraharo',   'Antananarivo, Antaninarenina', 6.50, TIMESTAMP '2026-12-11 15:30:00', 1, 15000.00, NULL, 0.00, 0.00, NULL, NULL, NULL, (SELECT id FROM drivers WHERE license_number = 'B-234567'), (SELECT id FROM vehicles WHERE plate_number = 'TX-102'), 'ASSIGNEE', NULL, (SELECT id FROM users WHERE username = 'dispatcher'), TIMESTAMP '2026-12-11 10:45:00', TIMESTAMP '2026-12-11 11:05:00', NULL, NULL, NULL),
  ('C-2026-000007', (SELECT id FROM clients WHERE phone = '0341112222'), 'Antananarivo, Analakely',   'Aéroport Ivato',            15.00, TIMESTAMP '2026-12-12 07:45:00', 2, 30000.00, NULL, 0.00, 0.00, NULL, NULL, NULL, NULL, NULL, 'EN_ATTENTE', NULL, (SELECT id FROM users WHERE username = 'user'), TIMESTAMP '2026-12-10 20:15:00', NULL, NULL, NULL, NULL),
  ('C-2026-000008', (SELECT id FROM clients WHERE phone = '0343334444'), 'Antananarivo, Ivandry',     'Toamasina (gare routière)', 32.00, TIMESTAMP '2026-12-12 10:00:00', 4, 62000.00, NULL, 0.00, 0.00, NULL, NULL, NULL, NULL, NULL, 'EN_ATTENTE', NULL, (SELECT id FROM users WHERE username = 'dispatcher'), TIMESTAMP '2026-12-11 09:30:00', NULL, NULL, NULL, NULL),
  ('C-2026-000009', (SELECT id FROM clients WHERE phone = '0344445555'), 'Antananarivo, Ambohijatovo','Antananarivo, Behoririka',  6.50, TIMESTAMP '2026-12-13 16:20:00', 1, 15000.00, NULL, 0.00, 0.00, NULL, NULL, NULL, NULL, NULL, 'EN_ATTENTE', NULL, (SELECT id FROM users WHERE username = 'dispatcher'), TIMESTAMP '2026-12-11 12:10:00', NULL, NULL, NULL, NULL),
  ('C-2026-000010', (SELECT id FROM clients WHERE phone = '0345556666'), 'Antananarivo, Rue du Bois', 'Antananarivo, Ambatobe',    18.40, TIMESTAMP '2026-12-08 07:00:00', 3, 36000.00, 38000.00, 2000.00, 0.00, 3800.00, 34200.00, 18.90, (SELECT id FROM drivers WHERE license_number = 'B-234567'), (SELECT id FROM vehicles WHERE plate_number = 'TX-102'), 'TERMINEE', NULL, (SELECT id FROM users WHERE username = 'dispatcher'), TIMESTAMP '2026-12-07 17:00:00', TIMESTAMP '2026-12-07 18:00:00', TIMESTAMP '2026-12-08 07:01:00', TIMESTAMP '2026-12-08 07:48:00', NULL),
  ('C-2026-000011', (SELECT id FROM clients WHERE phone = '0346667777'), 'Antananarivo, Andraharo',   'Antananarivo, Analakely',   9.10, TIMESTAMP '2026-12-09 12:30:00', 2, 21000.00, 21000.00, 0.00, 0.00, 2100.00, 18900.00, 9.40,  (SELECT id FROM drivers WHERE license_number = 'B-123456'), (SELECT id FROM vehicles WHERE plate_number = 'TX-101'), 'TERMINEE', NULL, (SELECT id FROM users WHERE username = 'dispatcher'), TIMESTAMP '2026-12-09 09:00:00', TIMESTAMP '2026-12-09 11:40:00', TIMESTAMP '2026-12-09 12:31:00', TIMESTAMP '2026-12-09 13:05:00', NULL),
  ('C-2026-000012', (SELECT id FROM clients WHERE phone = '0342223333'), 'Antananarivo, Behoririka',  'Antananarivo, Ivandry',     11.00, TIMESTAMP '2026-12-10 20:00:00', 1, 24000.00, NULL, 0.00, 0.00, NULL, NULL, NULL, NULL, NULL, 'ANNULEE', 'Demande annulée par le client', (SELECT id FROM users WHERE username = 'user'), TIMESTAMP '2026-12-10 14:00:00', NULL, NULL, NULL, TIMESTAMP '2026-12-10 14:35:00');

-- Historique des statuts des courses ----------------------------------
INSERT INTO ride_status_history (ride_id, previous_status, new_status, note, changed_at, changed_by) VALUES
  -- C-2026-000001
  ((SELECT id FROM rides WHERE reference = 'C-2026-000001'), NULL,        'EN_ATTENTE', 'Création de la course',              TIMESTAMP '2026-11-30 17:00:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000001'), 'EN_ATTENTE','ASSIGNEE',   'Attribution automatique',            TIMESTAMP '2026-12-01 07:50:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000001'), 'ASSIGNEE',  'EN_COURS',   NULL,                                TIMESTAMP '2026-12-01 08:31:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000001'), 'EN_COURS',  'TERMINEE',   'Course terminée, paiement reçu',    TIMESTAMP '2026-12-01 09:12:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  -- C-2026-000004 (annulée)
  ((SELECT id FROM rides WHERE reference = 'C-2026-000004'), NULL,        'EN_ATTENTE', 'Création de la course',              TIMESTAMP '2026-12-05 16:20:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000004'), 'EN_ATTENTE','ANNULEE',    'Client injoignable au téléphone',    TIMESTAMP '2026-12-06 09:40:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  -- C-2026-000005 (en cours)
  ((SELECT id FROM rides WHERE reference = 'C-2026-000005'), NULL,        'EN_ATTENTE', 'Création de la course',              TIMESTAMP '2026-12-10 18:05:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000005'), 'EN_ATTENTE','ASSIGNEE',   'Attribution automatique',            TIMESTAMP '2026-12-11 08:10:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000005'), 'ASSIGNEE',  'EN_COURS',   NULL,                                TIMESTAMP '2026-12-11 09:02:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  -- C-2026-000006 (assignée)
  ((SELECT id FROM rides WHERE reference = 'C-2026-000006'), NULL,        'EN_ATTENTE', 'Création de la course',              TIMESTAMP '2026-12-11 10:45:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000006'), 'EN_ATTENTE','ASSIGNEE',   'Dérogation : choix manuel du dispatcher', TIMESTAMP '2026-12-11 11:05:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  -- C-2026-000007 / 008 / 009 (en attente)
  ((SELECT id FROM rides WHERE reference = 'C-2026-000007'), NULL,        'EN_ATTENTE', 'Création de la course',              TIMESTAMP '2026-12-10 20:15:00', (SELECT id FROM users WHERE username = 'user')),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000008'), NULL,        'EN_ATTENTE', 'Création de la course',              TIMESTAMP '2026-12-11 09:30:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000009'), NULL,        'EN_ATTENTE', 'Création de la course',              TIMESTAMP '2026-12-11 12:10:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  -- C-2026-000010 / 0011 (terminées)
  ((SELECT id FROM rides WHERE reference = 'C-2026-000010'), NULL,        'EN_ATTENTE', 'Création de la course',              TIMESTAMP '2026-12-07 17:00:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000010'), 'EN_ATTENTE','ASSIGNEE',   'Attribution automatique',            TIMESTAMP '2026-12-07 18:00:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000010'), 'ASSIGNEE',  'EN_COURS',   NULL,                                TIMESTAMP '2026-12-08 07:01:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000010'), 'EN_COURS',  'TERMINEE',   'Course terminée',                   TIMESTAMP '2026-12-08 07:48:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000011'), NULL,        'EN_ATTENTE', 'Création de la course',              TIMESTAMP '2026-12-09 09:00:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000011'), 'EN_ATTENTE','ASSIGNEE',   'Attribution automatique',            TIMESTAMP '2026-12-09 11:40:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000011'), 'ASSIGNEE',  'EN_COURS',   NULL,                                TIMESTAMP '2026-12-09 12:31:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000011'), 'EN_COURS',  'TERMINEE',   'Course terminée',                   TIMESTAMP '2026-12-09 13:05:00', (SELECT id FROM users WHERE username = 'dispatcher')),
  -- C-2026-000012 (annulée par le client)
  ((SELECT id FROM rides WHERE reference = 'C-2026-000012'), NULL,        'EN_ATTENTE', 'Création de la course',              TIMESTAMP '2026-12-10 14:00:00', (SELECT id FROM users WHERE username = 'user')),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000012'), 'EN_ATTENTE','ANNULEE',    'Demande annulée par le client',      TIMESTAMP '2026-12-10 14:35:00', (SELECT id FROM users WHERE username = 'user'));

-- Candidats d'attribution (classement + dérogations) ------------------
INSERT INTO assignment_candidates (ride_id, driver_id, vehicle_id, score, candidate_rank, explanation, selected, override_used, override_reason, created_by, created_at) VALUES
  -- C-2026-000005 : meilleure candidate choisie (pas de dérogation)
  ((SELECT id FROM rides WHERE reference = 'C-2026-000005'), (SELECT id FROM drivers WHERE license_number = 'B-890123'), (SELECT id FROM vehicles WHERE plate_number = 'TX-103'), 0.7900, 1, 'Véhicule adapté (4 places), peu de courses récemment, permis valide', TRUE,  FALSE, NULL, (SELECT id FROM users WHERE username = 'dispatcher'), TIMESTAMP '2026-12-11 08:10:00'),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000005'), (SELECT id FROM drivers WHERE license_number = 'B-123456'), (SELECT id FROM vehicles WHERE plate_number = 'TX-101'), 0.7600, 2, 'Bonne adéquation véhicule, dernière course il y a 2 jours',        FALSE, FALSE, NULL, (SELECT id FROM users WHERE username = 'dispatcher'), TIMESTAMP '2026-12-11 08:10:00'),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000005'), (SELECT id FROM drivers WHERE license_number = 'B-234567'), (SELECT id FROM vehicles WHERE plate_number = 'TX-102'), 0.7100, 3, 'Disponible mais réservé pour une course à 15h30',                 FALSE, FALSE, NULL, (SELECT id FROM users WHERE username = 'dispatcher'), TIMESTAMP '2026-12-11 08:10:00'),
  -- C-2026-000006 : dérogation journalisée (choix du 2ᵉ candidat)
  ((SELECT id FROM rides WHERE reference = 'C-2026-000006'), (SELECT id FROM drivers WHERE license_number = 'B-123456'), (SELECT id FROM vehicles WHERE plate_number = 'TX-101'), 0.8100, 1, 'Meilleur score global : permis valide, véhicule disponible',       FALSE, FALSE, NULL, (SELECT id FROM users WHERE username = 'dispatcher'), TIMESTAMP '2026-12-11 11:05:00'),
  ((SELECT id FROM rides WHERE reference = 'C-2026-000006'), (SELECT id FROM drivers WHERE license_number = 'B-234567'), (SELECT id FROM vehicles WHERE plate_number = 'TX-102'), 0.7400, 2, 'Très proche du point de départ (Andraharo)',                      TRUE,  TRUE,  'Choix manuel du dispatcher : chauffeur plus proche du client', (SELECT id FROM users WHERE username = 'dispatcher'), TIMESTAMP '2026-12-11 11:05:00');
