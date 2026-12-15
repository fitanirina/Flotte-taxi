package com.example.taxifleet.controller.rest;

import com.example.taxifleet.dto.response.EstimateResponse;
import com.example.taxifleet.dto.response.PricingResponse;
import com.example.taxifleet.entity.RideType;
import com.example.taxifleet.service.PricingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/**
 * Grille tarifaire : consultation et estimation (tous les rôles connectés,
 * l'utilisateur USER en a besoin pour créer une course).
 * La mise à jour est réservée à l'ADMIN (voir SettingsController).
 */
@RestController
@RequestMapping("/api/v1/pricing")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DISPATCHER', 'USER')")
public class PricingController {

    private final PricingService pricingService;

    public PricingController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    /** GET /api/v1/pricing — grille courante. */
    @GetMapping
    public ResponseEntity<PricingResponse> getPricing() {
        return ResponseEntity.ok(pricingService.get());
    }

    /**
     * GET /api/v1/pricing/estimate?distanceKm=12.5&rideType=TRANSFERT_AEROPORT
     * — estimation calculée côté serveur avec la grille courante.
     */
    @GetMapping("/estimate")
    public ResponseEntity<EstimateResponse> estimate(
            @RequestParam BigDecimal distanceKm,
            @RequestParam(required = false) RideType rideType) {
        return ResponseEntity.ok(pricingService.estimate(distanceKm, rideType));
    }
}
