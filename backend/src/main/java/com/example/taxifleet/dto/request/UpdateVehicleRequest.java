package com.example.taxifleet.dto.request;

import com.example.taxifleet.entity.FuelType;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Mise à jour partielle d'un véhicule : PUT /api/v1/vehicles/{id}
 * (le statut se change via PATCH /{id}/status ; une variation de kilométrage
 * est automatiquement journalisée dans l'historique).
 */
public record UpdateVehicleRequest(
        @Size(max = 20) String plateNumber,
        @Size(max = 50) String brand,
        @Size(max = 50) String model,
        @Min(value = 1990, message = "L'année doit être supérieure ou égale à 1990") Integer modelYear,
        @Min(value = 1, message = "La capacité doit être d'au moins 1 place") Integer capacity,
        BigDecimal mileage,
        LocalDate inServiceDate,
        @Size(max = 500) String maintenanceNotes,
        FuelType fuelType,
        @Size(max = 30) String color,
        LocalDate insuranceExpiry,
        LocalDate inspectionExpiry) {
}
