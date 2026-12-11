package com.example.taxifleet.service;

import com.example.taxifleet.dto.request.AssignRideRequest;
import com.example.taxifleet.dto.response.CandidateResponse;
import com.example.taxifleet.dto.response.RideResponse;

import java.util.List;

/**
 * Service métier dédié à l'attribution automatique des courses :
 * éligibilité stricte, score pondéré configurable, classement explicable
 * et journalisation des dérogations.
 */
public interface AssignmentService {

    /** Candidats éligibles classés (score décroissant) avec explication lisible. */
    List<CandidateResponse> getCandidates(Long rideId);

    /**
     * Attribution : choisit un candidat éligible (le meilleur par défaut),
     * revérifie tout côté serveur et journalise le classement + la dérogation.
     */
    RideResponse assign(Long rideId, AssignRideRequest request);
}
