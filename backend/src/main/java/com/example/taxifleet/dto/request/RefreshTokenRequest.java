package com.example.taxifleet.dto.request;

import jakarta.validation.constraints.NotBlank;

/** Corps de la requête de renouvellement : POST /api/v1/auth/refresh */
public record RefreshTokenRequest(
        @NotBlank(message = "Le jeton de rafraîchissement est requis") String refreshToken) {
}
