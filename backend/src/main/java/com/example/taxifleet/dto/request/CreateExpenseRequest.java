package com.example.taxifleet.dto.request;

import com.example.taxifleet.entity.ExpenseCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Création d'une dépense : POST /api/v1/expenses */
public record CreateExpenseRequest(
        /** Véhicule (facultatif : dépense générale sinon). */
        Long vehicleId,
        @NotNull(message = "La catégorie est requise") ExpenseCategory category,
        @NotNull(message = "Le montant est requis")
        @DecimalMin(value = "0.01", message = "Le montant doit être supérieur à 0") BigDecimal amount,
        @NotNull(message = "La date est requise") LocalDate expenseDate,
        @Size(max = 300) String description) {
}
