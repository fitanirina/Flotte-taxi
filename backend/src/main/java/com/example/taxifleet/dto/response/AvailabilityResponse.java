package com.example.taxifleet.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Vue « Disponibilité » : tous les chauffeurs et véhicules non archivés,
 * pour l'écran de synthèse avec actualisation.
 */
public record AvailabilityResponse(
        List<DriverItem> drivers,
        List<VehicleItem> vehicles,
        LocalDateTime generatedAt) {

    /** Chauffeur non archivé avec ses disponibilités. */
    public record DriverItem(
            Long id,
            String name,
            String status,
            String licenseNumber,
            LocalDate licenseExpiryDate,
            LocalDateTime lastRideAt) {
    }

    /** Véhicule non archivé avec ses disponibilités. */
    public record VehicleItem(
            Long id,
            String registrationPlate,
            String brand,
            String model,
            String status,
            BigDecimal mileage,
            LocalDateTime lastRideAt) {
    }
}
