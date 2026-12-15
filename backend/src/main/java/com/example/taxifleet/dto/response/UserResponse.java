package com.example.taxifleet.dto.response;

import java.time.LocalDateTime;

/** Données d'un utilisateur renvoyées par l'API (jamais le mot de passe). */
public record UserResponse(
        Long id,
        String username,
        String fullName,
        String firstName,
        String lastName,
        String email,
        String role,
        boolean enabled,
        LocalDateTime createdAt) {
}
