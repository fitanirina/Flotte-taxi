package com.example.taxifleet.service;

import com.example.taxifleet.dto.request.CreateVehicleRequest;
import com.example.taxifleet.dto.request.UpdateVehicleRequest;
import com.example.taxifleet.dto.response.PageResponse;
import com.example.taxifleet.dto.response.VehicleHistoryResponse;
import com.example.taxifleet.dto.response.VehicleResponse;
import com.example.taxifleet.entity.VehicleStatus;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VehicleService {

    /** Liste filtrée : recherche (immatriculation, marque, modèle), statut, archivé ou non. */
    PageResponse<VehicleResponse> list(String q, VehicleStatus status, Boolean archived, Pageable pageable);

    VehicleResponse get(Long id);

    VehicleResponse create(CreateVehicleRequest request);

    VehicleResponse update(Long id, UpdateVehicleRequest request);

    /** Archivage logique (pas de suppression physique). */
    void archive(Long id);

    VehicleResponse restore(Long id);

    /** Changement de statut — écrit une ligne dans l'historique. */
    VehicleResponse changeStatus(Long id, VehicleStatus status, String note);

    /** Historique des changements de statut / kilométrage (du plus récent au plus ancien). */
    List<VehicleHistoryResponse> history(Long id);
}
