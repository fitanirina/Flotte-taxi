package com.example.taxifleet.dto.request;

import com.example.taxifleet.entity.VehicleStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Changement de statut d'un véhicule : PATCH /api/v1/vehicles/{id}/status */
public record VehicleStatusRequest(
        @NotNull(message = "Le statut est requis") VehicleStatus status,
        /** Note facultative journalisée dans l'historique (ex. « en maintenance »). */
        @Size(max = 300) String note) {
}
