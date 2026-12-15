package com.example.taxifleet.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Données d'une course renvoyées par l'API (liste et actions). */
public record RideResponse(
        Long id,
        String reference,
        ClientSummary client,
        String departureAddress,
        String destinationAddress,
        BigDecimal estimatedDistanceKm,
        LocalDateTime scheduledAt,
        Integer passengers,
        BigDecimal estimatedFare,
        BigDecimal finalFare,
        BigDecimal supplement,
        BigDecimal discount,
        BigDecimal commissionAmount,
        BigDecimal driverIncome,
        BigDecimal actualDistanceKm,
        DriverSummary driver,
        VehicleSummary vehicle,
        String status,
        String cancellationReason,
        String createdBy,
        LocalDateTime createdAt,
        LocalDateTime assignedAt,
        LocalDateTime startedAt,
        LocalDateTime finishedAt,
        LocalDateTime cancelledAt,
        String rideType,
        String paymentMethod,
        String paymentOperator) {

    public record ClientSummary(Long id, String firstName, String lastName,
                                String companyName, String phone) {
    }

    public record DriverSummary(Long id, String firstName, String lastName,
                                String phone, String status,
                                String licenseNumber, java.time.LocalDate licenseExpiryDate) {
    }

    public record VehicleSummary(Long id, String plateNumber, String brand,
                                 String model, Integer capacity, String status) {
    }
}
