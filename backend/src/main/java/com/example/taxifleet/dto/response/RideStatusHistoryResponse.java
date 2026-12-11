package com.example.taxifleet.dto.response;

import java.time.LocalDateTime;

/** Une transition de statut d'une course (auteur + date tracés). */
public record RideStatusHistoryResponse(
        Long id,
        String previousStatus,
        String newStatus,
        String note,
        LocalDateTime changedAt,
        String changedBy) {
}
