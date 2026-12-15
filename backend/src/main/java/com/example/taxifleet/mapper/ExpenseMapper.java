package com.example.taxifleet.mapper;

import com.example.taxifleet.dto.response.ExpenseResponse;
import com.example.taxifleet.entity.Expense;
import com.example.taxifleet.entity.Vehicle;

/** Transforme l'entité Expense en DTO de réponse. */
public final class ExpenseMapper {

    private ExpenseMapper() {
    }

    public static ExpenseResponse toResponse(Expense expense) {
        return new ExpenseResponse(
                expense.getId(),
                toVehicleSummary(expense.getVehicle()),
                expense.getCategory().name(),
                expense.getAmount(),
                expense.getExpenseDate(),
                expense.getDescription(),
                expense.getRecordedBy() != null ? expense.getRecordedBy().getUsername() : null,
                expense.getCreatedAt());
    }

    private static ExpenseResponse.VehicleSummary toVehicleSummary(Vehicle vehicle) {
        if (vehicle == null) {
            return null;
        }
        return new ExpenseResponse.VehicleSummary(
                vehicle.getId(),
                vehicle.getPlateNumber(),
                vehicle.getBrand(),
                vehicle.getModel());
    }
}
