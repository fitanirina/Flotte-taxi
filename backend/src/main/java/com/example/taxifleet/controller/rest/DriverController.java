package com.example.taxifleet.controller.rest;

import com.example.taxifleet.dto.request.CreateDriverRequest;
import com.example.taxifleet.dto.request.DriverStatusRequest;
import com.example.taxifleet.dto.request.LicenseFilter;
import com.example.taxifleet.dto.request.UpdateDriverRequest;
import com.example.taxifleet.dto.response.DriverResponse;
import com.example.taxifleet.dto.response.PageResponse;
import com.example.taxifleet.entity.DriverStatus;
import com.example.taxifleet.service.DriverService;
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

/**
 * Gestion des chauffeurs.
 * Lecture : tous les utilisateurs connectés (le dispatch en a besoin).
 * Écriture : MANAGER et ADMIN uniquement.
 */
@RestController
@RequestMapping("/api/v1/drivers")
public class DriverController {

    private final DriverService driverService;

    public DriverController(DriverService driverService) {
        this.driverService = driverService;
    }

    /**
     * GET /api/v1/drivers?q=…&status=…&license=…&archived=false&page=0&size=20&sort=lastName,asc
     * Recherche texte (nom, téléphone, permis), filtres de statut et de validité du permis.
     */
    @GetMapping
    public ResponseEntity<PageResponse<DriverResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) DriverStatus status,
            @RequestParam(required = false) LicenseFilter license,
            @RequestParam(required = false) Boolean archived,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(driverService.list(q, status, license, archived, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DriverResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(driverService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<DriverResponse> create(@Valid @RequestBody CreateDriverRequest request) {
        DriverResponse created = driverService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/drivers/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<DriverResponse> update(@PathVariable Long id,
                                                 @Valid @RequestBody UpdateDriverRequest request) {
        return ResponseEntity.ok(driverService.update(id, request));
    }

    /** Archivage logique (aucune suppression physique). */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<Void> archive(@PathVariable Long id) {
        driverService.archive(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<DriverResponse> restore(@PathVariable Long id) {
        return ResponseEntity.ok(driverService.restore(id));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<DriverResponse> changeStatus(@PathVariable Long id,
                                                       @Valid @RequestBody DriverStatusRequest request) {
        return ResponseEntity.ok(driverService.changeStatus(id, request.status()));
    }
}
