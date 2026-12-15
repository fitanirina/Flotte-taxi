-- =====================================================================
-- V4 — Lot 9 « FLOTTA » : fiches chauffeurs / véhicules / clients enrichies
-- Colonnes facultatives (aucune fonctionnalité existante affectée) +
-- données réalistes Madagascar (quartiers de Tana, catégories de permis,
-- couleurs/carburants du marché, échéances assurance & visite technique).
-- =====================================================================

-- 1. Chauffeurs : secteur d'intervention + catégorie de permis -----------
ALTER TABLE drivers ADD COLUMN sector VARCHAR(80);
ALTER TABLE drivers ADD COLUMN license_category VARCHAR(10);

-- 2. Véhicules : carburant, couleur, échéances ---------------------------
ALTER TABLE vehicles ADD COLUMN fuel_type VARCHAR(20);
ALTER TABLE vehicles ADD COLUMN color VARCHAR(30);
ALTER TABLE vehicles ADD COLUMN insurance_expiry DATE;
ALTER TABLE vehicles ADD COLUMN inspection_expiry DATE;
ALTER TABLE vehicles ADD CONSTRAINT chk_vehicles_fuel
    CHECK (fuel_type IS NULL OR fuel_type IN ('ESSENCE', 'DIESEL', 'HYBRIDE', 'ELECTRIQUE'));

-- 3. Clients : secteur + remarques ---------------------------------------
ALTER TABLE clients ADD COLUMN sector VARCHAR(80);
ALTER TABLE clients ADD COLUMN notes VARCHAR(300);

-- 4. Chauffeurs : secteurs d'intervention (Antananarivo) + permis --------
UPDATE drivers SET sector = 'Analakely',        license_category = 'B' WHERE license_number = 'B-123456';
UPDATE drivers SET sector = 'Ankorondrano',      license_category = 'B' WHERE license_number = 'B-234567';
UPDATE drivers SET sector = 'Ivato',             license_category = 'B' WHERE license_number = 'B-345678';
UPDATE drivers SET sector = 'Ambohijatovo',      license_category = 'C' WHERE license_number = 'B-456789';
UPDATE drivers SET sector = 'Andravoahangy',     license_category = 'B' WHERE license_number = 'B-567890';
UPDATE drivers SET sector = 'Isoraka',           license_category = 'B' WHERE license_number = 'B-678901';
UPDATE drivers SET sector = 'Ampefiloha',        license_category = 'B' WHERE license_number = 'B-789012';
UPDATE drivers SET sector = 'Antaninarenina',    license_category = 'C' WHERE license_number = 'B-890123';

-- 5. Véhicules : couleurs, carburants, échéances -------------------------
UPDATE vehicles SET color = 'Blanc',  fuel_type = 'ESSENCE',
                    insurance_expiry = DATE '2027-06-30', inspection_expiry = DATE '2026-08-31'
 WHERE plate_number = '1234 TB';
UPDATE vehicles SET color = 'Noir',   fuel_type = 'ESSENCE',
                    insurance_expiry = DATE '2027-01-31', inspection_expiry = DATE '2026-11-30'
 WHERE plate_number = '4567 AB';
UPDATE vehicles SET color = 'Gris',   fuel_type = 'ESSENCE',
                    insurance_expiry = DATE '2026-12-31', inspection_expiry = DATE '2026-07-31'
 WHERE plate_number = '8912 CD';
UPDATE vehicles SET color = 'Blanc',  fuel_type = 'DIESEL',
                    insurance_expiry = DATE '2027-04-30', inspection_expiry = DATE '2026-10-31'
 WHERE plate_number = '3456 EF';
UPDATE vehicles SET color = 'Argent', fuel_type = 'DIESEL',
                    insurance_expiry = DATE '2027-02-28', inspection_expiry = DATE '2026-12-15'
 WHERE plate_number = '6789 GH';
UPDATE vehicles SET color = 'Bleu',   fuel_type = 'ESSENCE',
                    insurance_expiry = DATE '2026-11-30', inspection_expiry = DATE '2026-06-30'
 WHERE plate_number = '2345 JK';

-- 6. Clients : secteurs de Tana + remarques utiles -----------------------
UPDATE clients SET sector = 'Analakely'      WHERE phone = '+261 34 11 222 33';
UPDATE clients SET sector = 'Ankorondrano'   WHERE phone = '+261 32 22 333 44';
UPDATE clients SET sector = 'Andravoahangy', notes = 'Entreprise de transport — facturation mensuelle'
 WHERE phone = '+261 33 33 444 55';
UPDATE clients SET sector = 'Ivato'          WHERE phone = '+261 34 44 555 66';
UPDATE clients SET sector = 'Antaninarenina', notes = 'Réservations groupe — prévoir un véhicule spacieux'
 WHERE phone = '+261 32 55 666 77';
UPDATE clients SET sector = 'Isoraka'        WHERE phone = '+261 33 66 777 88';
