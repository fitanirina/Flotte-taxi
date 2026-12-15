-- =====================================================================
-- V3 — Lot 8 « FLOTTA » :
--   1) types de course + modes de paiement (colonnes rides)
--   2) données de démonstration 100 % Madagascar
--      (noms, téléphones +261, immatriculations format démo,
--       modèles du marché malgache, tarifs de l'échelle 5 000 → 100 000 Ar)
-- Mises à jour idempotentes : V1 et V2 ne sont jamais modifiées.
-- =====================================================================

-- 1. Nouveaux champs des courses ---------------------------------------
ALTER TABLE rides ADD COLUMN ride_type VARCHAR(40) NOT NULL DEFAULT 'COURSE_IMMEDIATE';
ALTER TABLE rides ADD COLUMN payment_method VARCHAR(30);
ALTER TABLE rides ADD COLUMN payment_operator VARCHAR(30);

-- 2. Comptes : noms malgaches -------------------------------------------
UPDATE users SET full_name = 'Andry Rakoto'     WHERE username = 'admin';
UPDATE users SET full_name = 'Hery Randria'      WHERE username = 'manager';
UPDATE users SET full_name = 'Tiana Andrianina'  WHERE username = 'dispatcher';
UPDATE users SET full_name = 'Fara Rakotomalala' WHERE username = 'user';

-- 3. Chauffeurs : prénoms réalistes + téléphones au format +261 ---------
UPDATE drivers SET first_name = 'Andry', phone = '+261 34 12 345 67' WHERE license_number = 'B-123456';
UPDATE drivers SET first_name = 'Mialy', phone = '+261 32 45 678 90' WHERE license_number = 'B-234567';
UPDATE drivers SET first_name = 'Tiana', last_name = 'Andrianina', phone = '+261 33 21 456 78' WHERE license_number = 'B-345678';
UPDATE drivers SET last_name = 'Randria', phone = '+261 34 56 789 01' WHERE license_number = 'B-456789';
UPDATE drivers SET first_name = 'Fara', last_name = 'Rakotomalala', phone = '+261 32 67 890 12' WHERE license_number = 'B-567890';
UPDATE drivers SET first_name = 'Njaka', last_name = 'Rabe', phone = '+261 33 78 901 23' WHERE license_number = 'B-678901';
UPDATE drivers SET first_name = 'Toky', last_name = 'Razafindrakoto', phone = '+261 34 89 012 34' WHERE license_number = 'B-789012';
UPDATE drivers SET first_name = 'Fanja', last_name = 'Rasoa', phone = '+261 32 90 123 45' WHERE license_number = 'B-890123';

-- 4. Clients : téléphones au format +261 --------------------------------
UPDATE clients SET phone = '+261 34 11 222 33' WHERE phone = '0341112222';
UPDATE clients SET phone = '+261 32 22 333 44' WHERE phone = '0342223333';
UPDATE clients SET phone = '+261 33 33 444 55' WHERE phone = '0343334444';
UPDATE clients SET phone = '+261 34 44 555 66' WHERE phone = '0344445555';
UPDATE clients SET phone = '+261 32 55 666 77' WHERE phone = '0345556666';
UPDATE clients SET phone = '+261 33 66 777 88' WHERE phone = '0346667777';

-- 5. Véhicules : immatriculations format démo Madagascar + modèles ------
UPDATE vehicles SET plate_number = '1234 TB' WHERE plate_number = 'TX-101';
UPDATE vehicles SET plate_number = '4567 AB' WHERE plate_number = 'TX-102';
UPDATE vehicles SET plate_number = '8912 CD', brand = 'Toyota', model = 'Vitz' WHERE plate_number = 'TX-103';
UPDATE vehicles SET plate_number = '3456 EF' WHERE plate_number = 'TX-104';
UPDATE vehicles SET plate_number = '6789 GH' WHERE plate_number = 'TX-105';
UPDATE vehicles SET plate_number = '2345 JK', brand = 'Nissan', model = 'March' WHERE plate_number = 'TX-106';

-- 6. Tarifs alignés sur l'échelle de démonstration (Ar) ------------------
--    courte 5 000 · moyenne 12 000 · longue 25 000 · aéroport 60 000 · spéciale 100 000
--    commission société = 10 % (finance_settings), revenu = final − commission
UPDATE rides SET estimated_fare = 60000.00, final_fare = 60000.00,
                commission_amount = 6000.00, driver_income = 54000.00
 WHERE reference = 'C-2026-000002';
UPDATE rides SET estimated_fare = 12000.00, final_fare = 12000.00,
                commission_amount = 1200.00, driver_income = 10800.00
 WHERE reference = 'C-2026-000003';
UPDATE rides SET estimated_fare = 12000.00 WHERE reference = 'C-2026-000004';
UPDATE rides SET estimated_fare = 25000.00 WHERE reference = 'C-2026-000005';
UPDATE rides SET estimated_fare = 12000.00 WHERE reference = 'C-2026-000006';
UPDATE rides SET estimated_fare = 60000.00 WHERE reference = 'C-2026-000007';
UPDATE rides SET estimated_fare = 100000.00, estimated_distance_km = 325.00 WHERE reference = 'C-2026-000008';
UPDATE rides SET estimated_fare = 12000.00 WHERE reference = 'C-2026-000009';
UPDATE rides SET estimated_fare = 25000.00, supplement = 0.00, final_fare = 25000.00,
                commission_amount = 2500.00, driver_income = 22500.00
 WHERE reference = 'C-2026-000010';
UPDATE rides SET estimated_fare = 12000.00, final_fare = 12000.00,
                commission_amount = 1200.00, driver_income = 10800.00
 WHERE reference = 'C-2026-000011';
UPDATE rides SET estimated_fare = 25000.00 WHERE reference = 'C-2026-000012';

-- 7. Types de course ------------------------------------------------------
UPDATE rides SET ride_type = 'TRANSFERT_AEROPORT'   WHERE reference IN ('C-2026-000002', 'C-2026-000007');
UPDATE rides SET ride_type = 'COURSE_LONGUE_DISTANCE' WHERE reference = 'C-2026-000008';
UPDATE rides SET ride_type = 'COURSE_PROGRAMMEE'     WHERE reference IN ('C-2026-000004', 'C-2026-000006', 'C-2026-000009');

-- 8. Paiements des courses terminées (démo) -------------------------------
UPDATE rides SET payment_method = 'ESPECES'
 WHERE reference IN ('C-2026-000001', 'C-2026-000003', 'C-2026-000011');
UPDATE rides SET payment_method = 'MOBILE_MONEY', payment_operator = 'MVOLA'
 WHERE reference = 'C-2026-000002';
UPDATE rides SET payment_method = 'MOBILE_MONEY', payment_operator = 'ORANGE_MONEY'
 WHERE reference = 'C-2026-000010';
