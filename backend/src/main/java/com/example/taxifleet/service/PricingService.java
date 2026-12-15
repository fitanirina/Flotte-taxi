package com.example.taxifleet.service;

import com.example.taxifleet.dto.request.UpdatePricingRequest;
import com.example.taxifleet.dto.response.EstimateResponse;
import com.example.taxifleet.dto.response.PricingResponse;
import com.example.taxifleet.entity.RideType;

import java.math.BigDecimal;

/** Grille tarifaire : consultation, mise à jour (ADMIN) et estimation. */
public interface PricingService {

    /** Grille courante (ligne unique). */
    PricingResponse get();

    /** Mise à jour de la grille (ADMIN). */
    PricingResponse update(UpdatePricingRequest request);

    /** Estimation serveur : max(base + km × prix/km + supplément aéroport, minimum). */
    EstimateResponse estimate(BigDecimal distanceKm, RideType rideType);
}
