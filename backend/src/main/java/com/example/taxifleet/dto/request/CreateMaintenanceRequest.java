package com.example.taxifleet.dto.request;

import com.example.taxifleet.entity.MaintenanceType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Planification d'une maintenance : POST /api/v1/maintenance */
public record CreateMaintenanceRequest(
        @NotNull(message = "Le véhicule est requis") Long vehicleId,
        @NotNull(message = "Le type d'intervention est requis") MaintenanceType taskType,
        @Size(max = 300) String description,
        @NotNull(message = "La date prévue est requise") LocalDate plannedDate) {
}
