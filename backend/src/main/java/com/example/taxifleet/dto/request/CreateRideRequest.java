package com.example.taxifleet.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.example.taxifleet.entity.RideType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Création d'une course : POST /api/v1/rides */
public record CreateRideRequest(
        @NotNull(message = "Le client est requis") Long clientId,
        @NotBlank(message = "Le point de départ est requis") @Size(max = 200) String departureAddress,
        @NotBlank(message = "La destination est requise") @Size(max = 200) String destinationAddress,
        BigDecimal estimatedDistanceKm,
        @NotNull(message = "La date et l'heure souhaitées sont requises") LocalDateTime scheduledAt,
        @NotNull(message = "Le nombre de passagers est requis")
        @Min(value = 1, message = "Au moins 1 passager") Integer passengers,
        BigDecimal estimatedFare,
        /** Type de course (facultatif : COURSE_IMMEDIATE par défaut). */
        RideType rideType) {
}
