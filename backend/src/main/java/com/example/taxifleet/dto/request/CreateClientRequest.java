package com.example.taxifleet.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Création d'un client : POST /api/v1/clients
 * Deux modes : particulier (prénom + nom) OU entreprise (raison sociale).
 */
public record CreateClientRequest(
        @Size(max = 50) String firstName,
        @Size(max = 50) String lastName,
        @Size(max = 100) String companyName,
        @NotBlank(message = "Le téléphone est requis") @Size(max = 20) String phone,
        @Email(message = "L'adresse e-mail est invalide") @Size(max = 100) String email,
        @Size(max = 200) String address,
        @Size(max = 80) String sector,
        @Size(max = 300) String notes) {
}
