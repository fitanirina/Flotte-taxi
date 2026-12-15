package com.example.taxifleet.controller.rest;

import com.example.taxifleet.dto.request.ScoringSettingUpdateRequest;
import com.example.taxifleet.dto.request.UpdateFinanceSettingRequest;
import com.example.taxifleet.dto.request.UpdatePricingRequest;
import com.example.taxifleet.dto.response.FinanceSettingResponse;
import com.example.taxifleet.dto.response.PricingResponse;
import com.example.taxifleet.dto.response.ScoringSettingResponse;
import com.example.taxifleet.service.SettingsService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Paramètres administrables — réservés à l'ADMIN. */
@RestController
@RequestMapping("/api/v1/settings")
@PreAuthorize("hasRole('ADMIN')")
public class SettingsController {

    private final SettingsService settingsService;

    public SettingsController(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    /** GET /api/v1/settings/scoring — poids de l'algorithme (somme = 1). */
    @GetMapping("/scoring")
    public ResponseEntity<List<ScoringSettingResponse>> getScoring() {
        return ResponseEntity.ok(settingsService.getScoringSettings());
    }

    /**
     * PUT /api/v1/settings/scoring — mise à jour des poids.
     * Tous les critères requis, somme obligatoirement égale à 1.
     */
    @PutMapping("/scoring")
    public ResponseEntity<List<ScoringSettingResponse>> updateScoring(
            @Valid @RequestBody ScoringSettingUpdateRequest request) {
        return ResponseEntity.ok(settingsService.updateScoringSettings(request));
    }

    /** GET /api/v1/settings/finance — commission, devise (MGA), fuseau. */
    @GetMapping("/finance")
    public ResponseEntity<FinanceSettingResponse> getFinance() {
        return ResponseEntity.ok(settingsService.getFinanceSettings());
    }

    /** PUT /api/v1/settings/finance — mise à jour des paramètres financiers. */
    @PutMapping("/finance")
    public ResponseEntity<FinanceSettingResponse> updateFinance(
            @Valid @RequestBody UpdateFinanceSettingRequest request) {
        return ResponseEntity.ok(settingsService.updateFinanceSettings(request));
    }

    /** GET /api/v1/settings/pricing — grille tarifaire. */
    @GetMapping("/pricing")
    public ResponseEntity<PricingResponse> getPricing() {
        return ResponseEntity.ok(settingsService.getPricingSettings());
    }

    /** PUT /api/v1/settings/pricing — mise à jour de la grille (montants ≥ 0). */
    @PutMapping("/pricing")
    public ResponseEntity<PricingResponse> updatePricing(
            @Valid @RequestBody UpdatePricingRequest request) {
        return ResponseEntity.ok(settingsService.updatePricingSettings(request));
    }
}
