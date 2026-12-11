package com.example.taxifleet.dto.request;

import com.example.taxifleet.entity.CommissionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Mise à jour des paramètres financiers : PUT /api/v1/settings/finance
 * (la borne haute 100 % pour un pourcentage est validée en service,
 * un montant fixe pouvant dépasser 100 MGA).
 */
public record UpdateFinanceSettingRequest(
        @NotNull(message = "Le type de commission est requis") CommissionType commissionType,
        @NotNull(message = "La valeur de la commission est requise")
        @DecimalMin(value = "0", message = "La commission ne peut pas être négative") BigDecimal commissionValue,
        @Size(max = 10) String currency,
        @Size(max = 50) String timezone) {
}
