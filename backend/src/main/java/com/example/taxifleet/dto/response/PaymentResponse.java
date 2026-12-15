package com.example.taxifleet.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Paiement enregistré (jamais d'entité renvoyée telle quelle). */
public record PaymentResponse(
        Long id,
        RideSummary ride,
        BigDecimal amount,
        String method,
        String operator,
        String reference,
        LocalDateTime receivedAt,
        String notes,
        String recordedBy,
        LocalDateTime createdAt) {

    /** Résumé de la course liée. */
    public record RideSummary(Long id, String reference) {
    }
}
