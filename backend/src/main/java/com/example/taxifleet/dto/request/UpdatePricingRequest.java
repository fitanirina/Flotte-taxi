package com.example.taxifleet.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/** Mise à jour de la grille tarifaire : PUT /api/v1/settings/pricing */
public record UpdatePricingRequest(
        @NotNull(message = "Le frais de prise en charge est requis")
        @DecimalMin(value = "0", message = "Le montant ne peut pas être négatif") BigDecimal baseFare,
        @NotNull(message = "Le prix au kilomètre est requis")
        @DecimalMin(value = "0", message = "Le montant ne peut pas être négatif") BigDecimal pricePerKm,
        @NotNull(message = "Le tarif minimum est requis")
        @DecimalMin(value = "0", message = "Le montant ne peut pas être négatif") BigDecimal minimumFare,
        @NotNull(message = "Le supplément aéroport est requis")
        @DecimalMin(value = "0", message = "Le montant ne peut pas être négatif") BigDecimal airportSurcharge) {
}
