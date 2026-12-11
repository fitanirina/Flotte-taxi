package com.example.taxifleet.dto.response;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Vue synthétique de disponibilité (écran « Disponibilité ») :
 * tous les chauffeurs et véhicules non archivés + date d'actualisation.
 */
public record AvailabilityResponse(
        List<DriverResponse> drivers,
        List<VehicleResponse> vehicles,
        LocalDateTime generatedAt) {
}
