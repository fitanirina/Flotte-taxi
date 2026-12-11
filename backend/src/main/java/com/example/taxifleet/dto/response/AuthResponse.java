package com.example.taxifleet.dto.response;

/** Réponse de connexion / renouvellement : les deux jetons + le profil. */
public record AuthResponse(
        String accessToken,
        String refreshToken,
        UserResponse user) {
}
