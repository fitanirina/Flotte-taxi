package com.example.taxifleet.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Un poids de l'algorithme d'attribution (affiché à l'administrateur). */
public record ScoringSettingResponse(
        Long id,
        String code,
        String label,
        BigDecimal weight,
        String description,
        LocalDateTime updatedAt) {
}
