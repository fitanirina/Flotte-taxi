package com.example.taxifleet.dto.request;

import com.example.taxifleet.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/** Mise à jour partielle d'un compte (ADMIN uniquement) : PATCH /api/v1/users/{id} */
public record UpdateUserRequest(
        @Size(max = 100) String fullName,
        @Email(message = "L'adresse e-mail est invalide") @Size(max = 100) String email,
        Role role,
        Boolean enabled) {
}
