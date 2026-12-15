package com.example.taxifleet.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Grille tarifaire courante. */
public record PricingResponse(
        BigDecimal baseFare,
        BigDecimal pricePerKm,
        BigDecimal minimumFare,
        BigDecimal airportSurcharge,
        LocalDateTime updatedAt) {
}
