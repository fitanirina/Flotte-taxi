package com.example.taxifleet.dto.request;

import com.example.taxifleet.entity.DriverStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Création d'un chauffeur : POST /api/v1/drivers */
public record CreateDriverRequest(
        @NotBlank(message = "Le prénom est requis") @Size(max = 50) String firstName,
        @NotBlank(message = "Le nom est requis") @Size(max = 50) String lastName,
        @NotBlank(message = "Le téléphone est requis") @Size(max = 20) String phone,
        @Size(max = 200) String address,
        @NotBlank(message = "Le numéro de permis est requis") @Size(max = 50) String licenseNumber,
        @NotNull(message = "La date d'expiration du permis est requise") LocalDate licenseExpiryDate,
        @NotNull(message = "La date d'embauche est requise") @PastOrPresent(message = "La date d'embauche ne peut pas être dans le futur") LocalDate hireDate,
        /** Statut initial (optionnel : DISPONIBLE par défaut). */
        DriverStatus status,
        @Size(max = 300) String photoUrl,
        /** Véhicule associé (optionnel). */
        Long vehicleId,
        /** Secteur / quartier d'intervention (facultatif). */
        @Size(max = 80) String sector,
        /** Catégorie de permis (B, C, D…). */
        @Size(max = 10) String licenseCategory) {
}
