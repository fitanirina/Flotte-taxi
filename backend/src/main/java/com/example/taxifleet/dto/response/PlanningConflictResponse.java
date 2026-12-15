package com.example.taxifleet.dto.response;

import java.time.LocalDateTime;

/**
 * Conflit de planning : deux courses attribuées qui se chevauchent
 * pour le même chauffeur et/ou le même véhicule.
 * La durée des courses est estimée (2 min/km, minimum 30 min,
 * 60 min si distance inconnue) — identique à la règle d'attribution,
 * aucun GPS n'est utilisé.
 */
public record PlanningConflictResponse(
        /** DRIVER, VEHICLE ou BOTH. */
        String conflictType,
        RideSlot rideA,
        RideSlot rideB,
        LocalDateTime overlapStart,
        LocalDateTime overlapEnd) {

    /** Créneau estimé d'une course. */
    public record RideSlot(
            Long id,
            String reference,
            String driverLabel,
            String vehiclePlate,
            LocalDateTime scheduledAt,
            LocalDateTime estimatedEnd,
            String status) {
    }
}
