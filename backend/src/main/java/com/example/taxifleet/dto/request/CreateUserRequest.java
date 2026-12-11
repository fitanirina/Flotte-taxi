package com.example.taxifleet.dto.request;

import com.example.taxifleet.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Création d'un compte utilisateur (ADMIN uniquement) : POST /api/v1/users */
public record CreateUserRequest(
        @NotBlank(message = "Le nom d'utilisateur est requis")
        @Size(max = 50, message = "Le nom d'utilisateur ne doit pas dépasser 50 caractères") String username,
        @NotBlank(message = "Le mot de passe est requis")
        @Size(min = 6, max = 64, message = "Le mot de passe doit contenir entre 6 et 64 caractères") String password,
        @NotBlank(message = "Le nom complet est requis")
        @Size(max = 100) String fullName,
        @Email(message = "L'adresse e-mail est invalide")
        @Size(max = 100) String email,
        @NotNull(message = "Le rôle est requis") Role role) {
}
