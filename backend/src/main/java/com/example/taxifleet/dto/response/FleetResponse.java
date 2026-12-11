package com.example.taxifleet.dto.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * État de la flotte : disponibilités actuelles et taux d'utilisation
 * sur la période (part des véhicules ayant servi à au moins une course).
 */
public record FleetResponse(
        List<ActivityResponse.StatusCount> driversByStatus,
        List<ActivityResponse.StatusCount> vehiclesByStatus,
        long totalDrivers,
        long activeDrivers,
        long totalVehicles,
        long activeVehicles,
        long vehiclesUsedInPeriod,
        BigDecimal utilizationRate) {
}
