package com.example.taxifleet.service;

import com.example.taxifleet.dto.request.CompleteMaintenanceRequest;
import com.example.taxifleet.dto.request.CreateMaintenanceRequest;
import com.example.taxifleet.dto.response.MaintenanceResponse;
import com.example.taxifleet.entity.MaintenanceStatus;

import java.util.List;

/** Plan de maintenance (interventions planifiées). */
public interface MaintenanceService {

    /** Liste filtrée : véhicule et/ou statut. */
    List<MaintenanceResponse> list(Long vehicleId, MaintenanceStatus status);

    /** Planification d'une intervention. */
    MaintenanceResponse create(CreateMaintenanceRequest request);

    /** Démarrage d'une intervention (PLANIFIEE → EN_COURS). */
    MaintenanceResponse start(Long id);

    /** Achèvement (→ TERMINEE, date et coût réels). */
    MaintenanceResponse complete(Long id, CompleteMaintenanceRequest request);

    /** Annulation / suppression d'une intervention planifiée. */
    void delete(Long id);
}
