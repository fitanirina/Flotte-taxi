package com.example.taxifleet.controller.rest;

import com.example.taxifleet.dto.request.AssignRideRequest;
import com.example.taxifleet.dto.request.CancelRideRequest;
import com.example.taxifleet.dto.request.CompleteRideRequest;
import com.example.taxifleet.dto.request.CreateRideRequest;
import com.example.taxifleet.dto.response.CandidateResponse;
import com.example.taxifleet.dto.response.PageResponse;
import com.example.taxifleet.dto.response.RideDetailResponse;
import com.example.taxifleet.dto.response.RideResponse;
import com.example.taxifleet.entity.RideStatus;
import com.example.taxifleet.entity.RideType;
import com.example.taxifleet.service.AssignmentService;
import com.example.taxifleet.service.RideService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Cycle de vie complet d'une course :
 * création → attribution → démarrage → achèvement (ou annulation).
 *
 * Lecture : tous les utilisateurs connectés (un USER ne voit que ses courses).
 * Écriture sensible (assign/start/complete/cancel) : DISPATCHER, MANAGER, ADMIN.
 */
@RestController
@RequestMapping("/api/v1/rides")
public class RideController {

    private static final String CAN_DISPATCH = "hasAnyRole('DISPATCHER', 'MANAGER', 'ADMIN')";

    private final RideService rideService;
    private final AssignmentService assignmentService;

    public RideController(RideService rideService, AssignmentService assignmentService) {
        this.rideService = rideService;
        this.assignmentService = assignmentService;
    }

    /**
     * GET /api/v1/rides?q=…&status=…&clientId=…&driverId=…&from=…&to=…
     * Recherche (référence, départ, destination) + filtres + pagination côté serveur.
     */
    @GetMapping
    public ResponseEntity<PageResponse<RideResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) RideStatus status,
            @RequestParam(required = false) RideType rideType,
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) Long driverId,
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @PageableDefault(size = 20, sort = "scheduledAt") Pageable pageable) {
        return ResponseEntity.ok(rideService.list(q, status, rideType, clientId, driverId, vehicleId, from, to, pageable));
    }

    /** Fiche détaillée : course + historique des changements de statut. */
    @GetMapping("/{id}")
    public ResponseEntity<RideDetailResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(rideService.get(id));
    }

    /** Création (tous les rôles connectés : un USER peut déposer une demande). */
    @PostMapping
    public ResponseEntity<RideResponse> create(@Valid @RequestBody CreateRideRequest request) {
        RideResponse created = rideService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/rides/" + created.id())).body(created);
    }

    /** Candidats éligibles classés, avec score et explication lisible. */
    @GetMapping("/{id}/candidates")
    @PreAuthorize(CAN_DISPATCH)
    public ResponseEntity<List<CandidateResponse>> candidates(@PathVariable Long id) {
        return ResponseEntity.ok(assignmentService.getCandidates(id));
    }

    /** Attribution (meilleur candidat par défaut ; dérogation motivée possible). */
    @PostMapping("/{id}/assign")
    @PreAuthorize(CAN_DISPATCH)
    public ResponseEntity<RideResponse> assign(@PathVariable Long id,
                                               @Valid @RequestBody AssignRideRequest request) {
        return ResponseEntity.ok(assignmentService.assign(id, request));
    }

    /** ASSIGNEE → EN_COURS. */
    @PostMapping("/{id}/start")
    @PreAuthorize(CAN_DISPATCH)
    public ResponseEntity<RideResponse> start(@PathVariable Long id) {
        return ResponseEntity.ok(rideService.start(id));
    }

    /** EN_COURS → TERMINEE (montant final + libération des ressources). */
    @PostMapping("/{id}/complete")
    @PreAuthorize(CAN_DISPATCH)
    public ResponseEntity<RideResponse> complete(@PathVariable Long id,
                                                 @Valid @RequestBody CompleteRideRequest request) {
        return ResponseEntity.ok(rideService.complete(id, request));
    }

    /** → ANNULEE (motif obligatoire + libération des ressources). */
    @PostMapping("/{id}/cancel")
    @PreAuthorize(CAN_DISPATCH)
    public ResponseEntity<RideResponse> cancel(@PathVariable Long id,
                                               @Valid @RequestBody CancelRideRequest request) {
        return ResponseEntity.ok(rideService.cancel(id, request));
    }
}
