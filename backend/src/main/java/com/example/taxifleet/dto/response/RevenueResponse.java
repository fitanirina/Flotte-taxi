package com.example.taxifleet.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Revenus sur une période (courses TERMINEE uniquement) :
 * chiffre d'affaires, commissions, ventilation par chauffeur / véhicule / jour.
 */
public record RevenueResponse(
        BigDecimal totalRevenue,
        BigDecimal totalCommission,
        BigDecimal totalDriverIncome,
        long rideCount,
        BigDecimal averagePerRide,
        List<Breakdown> byDriver,
        List<Breakdown> byVehicle,
        List<DailyRevenue> daily) {

    /** Ventilation par chauffeur ou par véhicule. */
    public record Breakdown(Long id, String label, long rideCount,
                            BigDecimal revenue, BigDecimal commission, BigDecimal income) {
    }

    /** Évolution jour par jour. */
    public record DailyRevenue(LocalDate date, long rideCount, BigDecimal revenue) {
    }
}
