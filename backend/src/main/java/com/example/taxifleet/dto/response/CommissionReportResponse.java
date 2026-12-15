package com.example.taxifleet.dto.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * Rapport de commissions sur une période (courses TERMINEE) :
 * total, ventilation par chauffeur et par mois.
 */
public record CommissionReportResponse(
        BigDecimal totalCommission,
        long rideCount,
        List<Breakdown> byDriver,
        List<Monthly> byMonth) {

    /** Commissions par chauffeur. */
    public record Breakdown(Long id, String label, long rideCount, BigDecimal commission) {
    }

    /** Commissions par mois (AAAA-MM). */
    public record Monthly(String month, long rideCount, BigDecimal commission) {
    }
}
