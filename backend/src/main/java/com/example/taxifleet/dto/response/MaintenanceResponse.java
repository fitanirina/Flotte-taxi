package com.example.taxifleet.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Intervention de maintenance. */
public record MaintenanceResponse(
        Long id,
        VehicleSummary vehicle,
        String taskType,
        String description,
        LocalDate plannedDate,
        String status,
        BigDecimal cost,
        LocalDate doneDate,
        LocalDateTime createdAt) {

    /** Résumé du véhicule. */
    public record VehicleSummary(Long id, String plateNumber, String brand, String model) {
    }
}
