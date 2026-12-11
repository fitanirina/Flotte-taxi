package com.example.taxifleet.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Une ligne de l'historique d'un véhicule (statut / kilométrage). */
public record VehicleHistoryResponse(
        Long id,
        String previousStatus,
        String newStatus,
        BigDecimal mileage,
        String note,
        LocalDateTime changedAt,
        String changedBy) {
}
