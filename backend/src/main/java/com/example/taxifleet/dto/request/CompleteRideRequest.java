package com.example.taxifleet.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import com.example.taxifleet.entity.MobileMoneyOperator;
import com.example.taxifleet.entity.PaymentMethod;

import java.math.BigDecimal;

/**
 * Achèvement d'une course : POST /api/v1/rides/{id}/complete
 * La commission et le revenu du chauffeur sont recalculés côté serveur
 * d'après les paramètres financiers — jamais depuis le navigateur.
 */
public record CompleteRideRequest(
        @NotNull(message = "Le montant final est requis")
        @DecimalMin(value = "0", message = "Le montant final ne peut pas être négatif") BigDecimal finalFare,
        /** Suppléments déjà inclus dans le montant final (information). */
        BigDecimal supplement,
        /** Remises déjà déduites du montant final (information). */
        BigDecimal discount,
        /** Kilométrage réel parcouru (ajouté au kilométrage du véhicule). */
        @DecimalMin(value = "0", message = "La distance ne peut pas être négative") BigDecimal actualDistanceKm,
        /** Mode de paiement relevé à l'achèvement (facultatif). */
        PaymentMethod paymentMethod,
        /** Opérateur Mobile Money si paymentMethod = MOBILE_MONEY. */
        MobileMoneyOperator paymentOperator) {
}
