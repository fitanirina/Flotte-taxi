package com.example.taxifleet.controller.rest;

import com.example.taxifleet.dto.request.CreateVehicleRequest;
import com.example.taxifleet.dto.request.UpdateVehicleRequest;
import com.example.taxifleet.dto.request.VehicleStatusRequest;
import com.example.taxifleet.dto.response.PageResponse;
import com.example.taxifleet.dto.response.VehicleHistoryResponse;
import com.example.taxifleet.dto.response.VehicleResponse;
import com.example.taxifleet.entity.VehicleStatus;
import com.example.taxifleet.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Gestion des véhicules.
 * Lecture : tous les utilisateurs connectés.
 * Écriture : MANAGER et ADMIN uniquement.
 */
@RestController
@RequestMapping("/api/v1/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    /**
     * GET /api/v1/vehicles?q=…&status=…&archived=false&page=0&size=20&sort=id,asc
     * Recherche par immatriculation, marque ou modèle.
     */
    @GetMapping
    public ResponseEntity<PageResponse<VehicleResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) VehicleStatus status,
            @RequestParam(required = false) Boolean archived,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(vehicleService.list(q, status, archived, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleService.get(id));
    }

    /** Historique des changements de statut et de kilométrage. */
    @GetMapping("/{id}/history")
    public ResponseEntity<List<VehicleHistoryResponse>> history(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleService.history(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<VehicleResponse> create(@Valid @RequestBody CreateVehicleRequest request) {
        VehicleResponse created = vehicleService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/vehicles/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<VehicleResponse> update(@PathVariable Long id,
                                                  @Valid @RequestBody UpdateVehicleRequest request) {
        return ResponseEntity.ok(vehicleService.update(id, request));
    }

    /** Archivage logique (aucune suppression physique). */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<Void> archive(@PathVariable Long id) {
        vehicleService.archive(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<VehicleResponse> restore(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleService.restore(id));
    }

    /** Changement de statut — journalisé dans l'historique. */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<VehicleResponse> changeStatus(@PathVariable Long id,
                                                        @Valid @RequestBody VehicleStatusRequest request) {
        return ResponseEntity.ok(vehicleService.changeStatus(id, request.status(), request.note()));
    }
}
