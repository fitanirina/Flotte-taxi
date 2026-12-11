package com.example.taxifleet.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Annulation d'une course : POST /api/v1/rides/{id}/cancel (motif obligatoire). */
public record CancelRideRequest(
        @NotBlank(message = "Le motif d'annulation est requis")
        @Size(max = 300, message = "Le motif ne doit pas dépasser 300 caractères") String reason) {
}
