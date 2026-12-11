package com.example.taxifleet.dto.request;

import com.example.taxifleet.entity.DriverStatus;
import jakarta.validation.constraints.NotNull;

/** Changement de statut d'un chauffeur : PATCH /api/v1/drivers/{id}/status */
public record DriverStatusRequest(
        @NotNull(message = "Le statut est requis") DriverStatus status) {
}
