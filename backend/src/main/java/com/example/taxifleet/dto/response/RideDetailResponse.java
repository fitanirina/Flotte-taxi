package com.example.taxifleet.dto.response;

import java.util.List;

/** Fiche détaillée d'une course : la course + l'historique de ses statuts. */
public record RideDetailResponse(
        RideResponse ride,
        List<RideStatusHistoryResponse> history) {
}
