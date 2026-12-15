package com.example.taxifleet.dto.request;

import com.example.taxifleet.entity.MobileMoneyOperator;
import com.example.taxifleet.entity.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Enregistrement manuel d'un paiement reçu : POST /api/v1/payments
 * (aucune transaction externe n'est effectuée — saisie de la réalité).
 */
public record CreatePaymentRequest(
        @NotNull(message = "La course est requise") Long rideId,
        @NotNull(message = "Le montant est requis")
        @DecimalMin(value = "0.01", message = "Le montant doit être supérieur à 0") BigDecimal amount,
        @NotNull(message = "Le mode de paiement est requis") PaymentMethod method,
        /** Requis si method = MOBILE_MONEY (validé en service). */
        MobileMoneyOperator operator,
        @Size(max = 100) String reference,
        /** Date de réception (facultatif : maintenant par défaut). */
        LocalDateTime receivedAt,
        @Size(max = 300) String notes) {
}
