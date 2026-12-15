package com.example.taxifleet.controller.rest;

import com.example.taxifleet.dto.request.CompleteMaintenanceRequest;
import com.example.taxifleet.dto.request.CreateMaintenanceRequest;
import com.example.taxifleet.dto.response.MaintenanceResponse;
import com.example.taxifleet.entity.MaintenanceStatus;
import com.example.taxifleet.service.MaintenanceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Plan de maintenance — réservé à l'ADMIN et au MANAGER. */
@RestController
@RequestMapping("/api/v1/maintenance")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    public MaintenanceController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    /** GET /api/v1/maintenance?vehicleId=&status= */
    @GetMapping
    public ResponseEntity<List<MaintenanceResponse>> list(
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) MaintenanceStatus status) {
        return ResponseEntity.ok(maintenanceService.list(vehicleId, status));
    }

    /** POST /api/v1/maintenance — planifier une intervention. */
    @PostMapping
    public ResponseEntity<MaintenanceResponse> create(
            @Valid @RequestBody CreateMaintenanceRequest request) {
        return ResponseEntity.ok(maintenanceService.create(request));
    }

    /** PATCH /api/v1/maintenance/{id}/start — démarrer. */
    @PatchMapping("/{id}/start")
    public ResponseEntity<MaintenanceResponse> start(@PathVariable Long id) {
        return ResponseEntity.ok(maintenanceService.start(id));
    }

    /** PATCH /api/v1/maintenance/{id}/complete — terminer (date + coût réels). */
    @PatchMapping("/{id}/complete")
    public ResponseEntity<MaintenanceResponse> complete(
            @PathVariable Long id,
            @Valid @RequestBody CompleteMaintenanceRequest request) {
        return ResponseEntity.ok(maintenanceService.complete(id, request));
    }

    /** DELETE /api/v1/maintenance/{id} — annuler une intervention planifiée. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        maintenanceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
