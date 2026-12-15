package com.example.taxifleet.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Dépense enregistrée. */
public record ExpenseResponse(
        Long id,
        VehicleSummary vehicle,
        String category,
        BigDecimal amount,
        LocalDate expenseDate,
        String description,
        String recordedBy,
        LocalDateTime createdAt) {

    /** Résumé du véhicule lié (null pour une dépense générale). */
    public record VehicleSummary(Long id, String plateNumber, String brand, String model) {
    }
}
