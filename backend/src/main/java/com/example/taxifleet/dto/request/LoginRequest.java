package com.example.taxifleet.dto.request;

import jakarta.validation.constraints.NotBlank;

/** Corps de la requête de connexion : POST /api/v1/auth/login */
public record LoginRequest(
        @NotBlank(message = "Le nom d'utilisateur est requis") String username,
        @NotBlank(message = "Le mot de passe est requis") String password) {
}
