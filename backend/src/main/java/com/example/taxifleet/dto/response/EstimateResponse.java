package com.example.taxifleet.dto.response;

import java.math.BigDecimal;

/** Estimation de tarif calculée côté serveur avec la grille courante. */
public record EstimateResponse(
        BigDecimal distanceKm,
        String rideType,
        BigDecimal estimatedFare) {
}
