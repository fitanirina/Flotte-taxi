package com.example.taxifleet.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Changement du mot de passe de l'utilisateur connecté : POST /api/v1/auth/change-password */
public record ChangePasswordRequest(
        @NotBlank(message = "Le mot de passe actuel est requis") String currentPassword,
        @NotBlank(message = "Le nouveau mot de passe est requis")
        @Size(min = 6, message = "Le nouveau mot de passe doit contenir au moins 6 caractères") String newPassword) {
}
