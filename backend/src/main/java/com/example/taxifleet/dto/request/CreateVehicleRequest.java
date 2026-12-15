package com.example.taxifleet.dto.request;

import com.example.taxifleet.entity.FuelType;
import com.example.taxifleet.entity.VehicleStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Création d'un véhicule : POST /api/v1/vehicles */
public record CreateVehicleRequest(
        @NotBlank(message = "L'immatriculation est requise") @Size(max = 20) String plateNumber,
        @NotBlank(message = "La marque est requise") @Size(max = 50) String brand,
        @NotBlank(message = "Le modèle est requis") @Size(max = 50) String model,
        @NotNull(message = "L'année est requise") @Min(value = 1990, message = "L'année doit être supérieure ou égale à 1990") Integer modelYear,
        @NotNull(message = "La capacité est requise") @Min(value = 1, message = "La capacité doit être d'au moins 1 place") Integer capacity,
        /** Kilométrage initial (0 par défaut). */
        BigDecimal mileage,
        /** Statut initial (optionnel : DISPONIBLE par défaut). */
        VehicleStatus status,
        LocalDate inServiceDate,
        @Size(max = 500) String maintenanceNotes,
        /** Carburant (optionnel). */
        FuelType fuelType,
        @Size(max = 30) String color,
        LocalDate insuranceExpiry,
        LocalDate inspectionExpiry) {
}
