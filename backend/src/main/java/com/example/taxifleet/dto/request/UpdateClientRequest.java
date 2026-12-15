package com.example.taxifleet.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/** Mise à jour partielle d'un client : PUT /api/v1/clients/{id} */
public record UpdateClientRequest(
        @Size(max = 50) String firstName,
        @Size(max = 50) String lastName,
        @Size(max = 100) String companyName,
        @Size(max = 20) String phone,
        @Email(message = "L'adresse e-mail est invalide") @Size(max = 100) String email,
        @Size(max = 200) String address,
        @Size(max = 80) String sector,
        @Size(max = 300) String notes) {
}
