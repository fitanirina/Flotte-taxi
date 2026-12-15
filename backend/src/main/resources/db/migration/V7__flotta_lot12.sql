-- =====================================================================
-- V7 — Lot 12 « FLOTTA » : conflit de planning de démonstration.
-- C-2026-000013 partage le chauffeur (Mialy Rasoanaivo) ET le véhicule
-- (4567 AB) avec C-2026-000006 (11/12 15:30 → durée estimée 16:00) :
-- créneau 15:45 → 16:15 → chevauchement BOTH de15 minutes, visible
-- dans la page Planning. Aucun autre enregistrement n'est modifié.
-- =====================================================================
INSERT INTO rides (reference, client_id, departure_address, destination_address,
                   estimated_distance_km, scheduled_at, passengers, estimated_fare,
                   status, driver_id, vehicle_id, created_by, created_at, assigned_at)
VALUES ('C-2026-000013',
        (SELECT id FROM clients WHERE phone = '0341112222'),
        'Antananarivo, Analakely',
        'Antananarivo, Isoraka',
        5.00,
        TIMESTAMP '2026-12-11 15:45:00',
        1,
        6000.00,
        'ASSIGNEE',
        (SELECT id FROM drivers WHERE license_number = 'B-234567'),
        (SELECT id FROM vehicles WHERE plate_number = '4567 AB'),
        (SELECT id FROM users WHERE username = 'dispatcher'),
        TIMESTAMP '2026-12-11 09:00:00',
        TIMESTAMP '2026-12-11 09:30:00');

INSERT INTO ride_status_history (ride_id, previous_status, new_status, note, changed_at, changed_by)
VALUES ((SELECT id FROM rides WHERE reference = 'C-2026-000013'),
        NULL, 'EN_ATTENTE', 'Création de la course',
        TIMESTAMP '2026-12-11 09:00:00',
        (SELECT id FROM users WHERE username = 'dispatcher'));

INSERT INTO ride_status_history (ride_id, previous_status, new_status, note, changed_at, changed_by)
VALUES ((SELECT id FROM rides WHERE reference = 'C-2026-000013'),
        'EN_ATTENTE', 'ASSIGNEE', 'Attribution — conflit de démonstration',
        TIMESTAMP '2026-12-11 09:30:00',
        (SELECT id FROM users WHERE username = 'dispatcher'));
