package com.example.taxifleet.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Paramètres financiers (commission, devise, fuseau horaire). */
public record FinanceSettingResponse(
        String commissionType,
        BigDecimal commissionValue,
        String currency,
        String timezone,
        LocalDateTime updatedAt) {
}
