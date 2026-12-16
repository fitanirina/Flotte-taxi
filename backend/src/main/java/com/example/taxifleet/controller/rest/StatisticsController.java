package com.example.taxifleet.controller.rest;

import com.example.taxifleet.dto.response.ActivityResponse;
import com.example.taxifleet.dto.response.CommissionReportResponse;
import com.example.taxifleet.dto.response.ProfitabilityResponse;
import com.example.taxifleet.dto.response.FleetResponse;
import com.example.taxifleet.dto.response.RevenueResponse;
import com.example.taxifleet.service.StatisticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * Statistiques agrégées (calculées côté serveur).
 * Réservées aux rôles MANAGER et ADMIN, filtrables par période,
 * et pour les revenus par chauffeur / véhicule.
 */
@RestController
@RequestMapping("/api/v1/statistics")
@PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    /**
     * GET /api/v1/statistics/revenue?from=2026-12-01T00:00:00&to=2026-12-31T23:59:59
     *     &driverId=1&vehicleId=2
     * Chiffre d'affaires des courses TERMINEE uniquement.
     */
    @GetMapping("/revenue")
    public ResponseEntity<RevenueResponse> revenue(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(required = false) Long driverId,
            @RequestParam(required = false) Long vehicleId) {
        return ResponseEntity.ok(statisticsService.revenue(from, to, driverId, vehicleId));
    }

    /** GET /api/v1/statistics/activity?from=…&to=… — volumes, annulations, distances. */
    @GetMapping("/activity")
    public ResponseEntity<ActivityResponse> activity(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(statisticsService.activity(from, to));
    }

    /** GET /api/v1/statistics/commissions?from=…&to=… — rapport de commissions. */
    @GetMapping("/commissions")
    public ResponseEntity<CommissionReportResponse> commissions(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(statisticsService.commissions(from, to));
    }

    /** GET /api/v1/statistics/profitability?from=…&to=… — rentabilité par véhicule. */
    @GetMapping("/profitability")
    public ResponseEntity<ProfitabilityResponse> profitability(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(statisticsService.profitability(from, to));
    }

    /** GET /api/v1/statistics/fleet?from=…&to=… — disponibilités et taux d'utilisation. */
    @GetMapping("/fleet")
    public ResponseEntity<FleetResponse> fleet(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(statisticsService.fleet(from, to));
    }
}
