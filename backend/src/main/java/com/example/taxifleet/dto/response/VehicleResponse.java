package com.example.taxifleet.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Données d'un véhicule renvoyées par l'API. */
public record VehicleResponse(
        Long id,
        String plateNumber,
        String brand,
        String model,
        Integer modelYear,
        Integer capacity,
        BigDecimal mileage,
        String status,
        LocalDate inServiceDate,
        String maintenanceNotes,
        boolean archived,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        String fuelType,
        String color,
        LocalDate insuranceExpiry,
        LocalDate inspectionExpiry) {
}
