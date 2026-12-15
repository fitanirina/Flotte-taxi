package com.example.taxifleet.controller.rest;

import com.example.taxifleet.dto.response.PlanningConflictResponse;
import com.example.taxifleet.service.PlanningService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Planning : détection des conflits de créneaux attribués
 * (chauffeur et/ou véhicule), sur une période facultative.
 */
@RestController
@RequestMapping("/api/v1/planning")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DISPATCHER', 'USER')")
public class PlanningController {

    private final PlanningService planningService;

    public PlanningController(PlanningService planningService) {
        this.planningService = planningService;
    }

    /** GET /api/v1/planning/conflicts?from=…&to=… */
    @GetMapping("/conflicts")
    public ResponseEntity<List<PlanningConflictResponse>> conflicts(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(planningService.conflicts(from, to));
    }
}
