package com.example.taxifleet.service;

import com.example.taxifleet.dto.response.ActivityResponse;
import com.example.taxifleet.dto.response.CommissionReportResponse;
import com.example.taxifleet.dto.response.ProfitabilityResponse;
import com.example.taxifleet.dto.response.FleetResponse;
import com.example.taxifleet.dto.response.RevenueResponse;

import java.time.LocalDateTime;

/** Statistiques agrégées — tous les calculs sont effectués côté serveur. */
public interface StatisticsService {

    /** Chiffre d'affaires, commissions et revenus (courses TERMINEE uniquement). */
    RevenueResponse revenue(LocalDateTime from, LocalDateTime to, Long driverId, Long vehicleId);

    /** Activité : volumes, taux d'annulation, distances, chauffeurs actifs. */
    ActivityResponse activity(LocalDateTime from, LocalDateTime to);

    /** État et taux d'utilisation de la flotte. */
    FleetResponse fleet(LocalDateTime from, LocalDateTime to);

    /** Rapport de commissions : total, par chauffeur, par mois (TERMINEE). */
    CommissionReportResponse commissions(LocalDateTime from, LocalDateTime to);

    /** Rentabilité par véhicule : recettes terminées − dépenses du véhicule. */
    ProfitabilityResponse profitability(LocalDateTime from, LocalDateTime to);
}
