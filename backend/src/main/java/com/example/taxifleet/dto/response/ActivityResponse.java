package com.example.taxifleet.dto.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * Activité de la flotte sur une période :
 * volumes de courses, taux d'annulation, distances, chauffeurs les plus actifs
 * et répartition actuelle des statuts des chauffeurs.
 */
public record ActivityResponse(
        long totalRides,
        List<StatusCount> ridesByStatus,
        List<DriverActivity> ridesByDriver,
        DriverActivity mostActiveDriver,
        BigDecimal cancellationRate,
        BigDecimal totalDistanceKm,
        BigDecimal averageDistanceKm,
        List<StatusCount> driversByStatus) {

    /** Nombre d'éléments par statut. */
    public record StatusCount(String status, long count) {
    }

    /** Activité d'un chauffeur sur la période. */
    public record DriverActivity(Long driverId, String name, long rideCount) {
    }
}
