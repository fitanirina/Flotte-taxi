package com.example.taxifleet.controller.rest;

import com.example.taxifleet.dto.response.AvailabilityResponse;
import com.example.taxifleet.service.FleetService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Vue synthétique de disponibilité pour l'écran « Disponibilité » :
 * tous les chauffeurs et véhicules non archivés en un seul appel.
 */
@RestController
@RequestMapping("/api/v1/fleet")
public class FleetController {

    private final FleetService fleetService;

    public FleetController(FleetService fleetService) {
        this.fleetService = fleetService;
    }

    @GetMapping("/availability")
    public ResponseEntity<AvailabilityResponse> availability() {
        return ResponseEntity.ok(fleetService.getAvailability());
    }
}
