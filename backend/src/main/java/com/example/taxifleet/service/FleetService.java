package com.example.taxifleet.service;

import com.example.taxifleet.dto.response.AvailabilityResponse;

/** Vue synthétique de disponibilité de la flotte. */
public interface FleetService {

    /** Tous les chauffeurs et véhicules non archivés, avec date d'actualisation. */
    AvailabilityResponse getAvailability();
}
