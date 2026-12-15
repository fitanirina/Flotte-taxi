package com.example.taxifleet.dto.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * Rentabilité par véhicule sur une période :
 * recettes des courses terminées − dépenses liées au véhicule.
 * Les dépenses générales (sans véhicule) sont comptées dans les totaux
 * uniquement.
 */
public record ProfitabilityResponse(
        BigDecimal totalRevenue,
        BigDecimal totalExpenses,
        BigDecimal totalProfit,
        long rideCount,
        List<VehicleProfit> byVehicle) {

    /** Rentabilité d'un véhicule. */
    public record VehicleProfit(
            Long id,
            String label,
            long rideCount,
            BigDecimal revenue,
            BigDecimal expenses,
            BigDecimal profit) {
    }
}
