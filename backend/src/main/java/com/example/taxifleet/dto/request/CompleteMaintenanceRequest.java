package com.example.taxifleet.dto.request;

import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Achèvement d'une maintenance : PATCH /api/v1/maintenance/{id}/complete */
public record CompleteMaintenanceRequest(
        /** Date d'achèvement (facultatif : aujourd'hui). */
        LocalDate doneDate,
        /** Coût réel (facultatif). */
        @DecimalMin(value = "0", message = "Le coût ne peut pas être négatif") BigDecimal cost) {
}
