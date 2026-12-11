package com.example.taxifleet.dto.response;

import java.math.BigDecimal;

/**
 * Candidat éligible à l'attribution, classé par score décroissant.
 * Retourné par GET /api/v1/rides/{id}/candidates (calculé à la volée).
 */
public record CandidateResponse(
        RideResponse.DriverSummary driver,
        RideResponse.VehicleSummary vehicle,
        BigDecimal score,
        int rank,
        String explanation) {
}
