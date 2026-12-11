package com.example.taxifleet.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Attribution d'une course : POST /api/v1/rides/{id}/assign */
public record AssignRideRequest(
        @NotNull(message = "Le chauffeur est requis") Long driverId,
        /**
         * Véhicule (facultatif) : s'il est omis, on utilise le véhicule associé
         * au chauffeur. S'il est fourni, il doit être exactement ce véhicule.
         */
        Long vehicleId,
        /** Obligatoire si le choix n'est pas le meilleur candidat (dérogation). */
        @Size(max = 300) String overrideReason) {
}
