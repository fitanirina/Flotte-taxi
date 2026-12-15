package com.example.taxifleet.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Données d'un chauffeur renvoyées par l'API. */
public record DriverResponse(
        Long id,
        String firstName,
        String lastName,
        String phone,
        String address,
        String licenseNumber,
        LocalDate licenseExpiryDate,
        LocalDate hireDate,
        String status,
        String photoUrl,
        boolean archived,
        VehicleSummary vehicle,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        String sector,
        String licenseCategory) {

    /** Résumé du véhicule associé (évite d'envoyer toute l'entité). */
    public record VehicleSummary(Long id, String plateNumber, String brand,
                                 String model, Integer capacity, String status) {
    }
}
