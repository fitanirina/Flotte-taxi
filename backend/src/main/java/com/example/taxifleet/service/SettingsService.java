package com.example.taxifleet.service;

import com.example.taxifleet.dto.request.ScoringSettingUpdateRequest;
import com.example.taxifleet.dto.request.UpdateFinanceSettingRequest;
import com.example.taxifleet.dto.request.UpdatePricingRequest;
import com.example.taxifleet.dto.response.FinanceSettingResponse;
import com.example.taxifleet.dto.response.PricingResponse;
import com.example.taxifleet.dto.response.ScoringSettingResponse;

import java.util.List;

/** Paramètres administrables : algorithme d'attribution et règles financières. */
public interface SettingsService {

    /** Liste des poids de l'algorithme (somme = 1). */
    List<ScoringSettingResponse> getScoringSettings();

    /** Mise à jour des poids — la somme doit rester égale à 1. */
    List<ScoringSettingResponse> updateScoringSettings(ScoringSettingUpdateRequest request);

    /** Paramètres financiers (commission, devise, fuseau). */
    FinanceSettingResponse getFinanceSettings();

    /** Mise à jour des paramètres financiers. */
    FinanceSettingResponse updateFinanceSettings(UpdateFinanceSettingRequest request);

    /** GET /settings/pricing — grille tarifaire courante. */
    PricingResponse getPricingSettings();

    /** PUT /settings/pricing — mise à jour de la grille (montants ≥ 0). */
    PricingResponse updatePricingSettings(UpdatePricingRequest request);
}
