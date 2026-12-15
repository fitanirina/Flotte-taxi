package com.example.taxifleet.dto.request;

import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Mise à jour partielle d'un chauffeur : PUT /api/v1/drivers/{id}
 * (champs facultatifs ; le statut se change via PATCH /{id}/status).
 */
public record UpdateDriverRequest(
        @Size(max = 50) String firstName,
        @Size(max = 50) String lastName,
        @Size(max = 20) String phone,
        @Size(max = 200) String address,
        @Size(max = 50) String licenseNumber,
        LocalDate licenseExpiryDate,
        LocalDate hireDate,
        @Size(max = 300) String photoUrl,
        /** Véhicule associé (un identifiant seul est pris en compte). */
        Long vehicleId,
        @Size(max = 80) String sector,
        @Size(max = 10) String licenseCategory) {
}
