package com.example.taxifleet.service;

import com.example.taxifleet.dto.request.CancelRideRequest;
import com.example.taxifleet.dto.request.CompleteRideRequest;
import com.example.taxifleet.dto.request.CreateRideRequest;
import com.example.taxifleet.dto.response.PageResponse;
import com.example.taxifleet.dto.response.RideDetailResponse;
import com.example.taxifleet.dto.response.RideResponse;
import com.example.taxifleet.entity.RideStatus;
import com.example.taxifleet.entity.RideType;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface RideService {

    /** Liste filtrée : recherche texte, statut, client, chauffeur, période. */
    PageResponse<RideResponse> list(String q, RideStatus status, RideType rideType,
                                    Long clientId, Long driverId, Long vehicleId,
                                    LocalDateTime from, LocalDateTime to, Pageable pageable);

    /** Fiche détaillée : course + historique des statuts. */
    RideDetailResponse get(Long id);

    RideResponse create(CreateRideRequest request);

    /** ASSIGNEE → EN_COURS (véfifie chauffeur et véhicule toujours valides). */
    RideResponse start(Long id);

    /** EN_COURS → TERMINEE : montant final, commission, libération des ressources. */
    RideResponse complete(Long id, CompleteRideRequest request);

    /** → ANNULEE : motif obligatoire, libération des ressources. */
    RideResponse cancel(Long id, CancelRideRequest request);
}
