package com.example.taxifleet.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

/**
 * Mise à jour des poids de l'algorithme : PUT /api/v1/settings/scoring
 * Tous les codes existants doivent être fournis et la somme doit valoir 1.
 */
public record ScoringSettingUpdateRequest(
        @NotEmpty(message = "Au moins un poids est requis") List<WeightItem> weights) {

    public record WeightItem(
            @NotBlank(message = "Le code du critère est requis") String code,
            @NotNull(message = "Le poids est requis")
            @DecimalMin(value = "0", message = "Le poids doit être entre 0 et 1")
            @DecimalMax(value = "1", message = "Le poids doit être entre 0 et 1") BigDecimal weight) {
    }
}
