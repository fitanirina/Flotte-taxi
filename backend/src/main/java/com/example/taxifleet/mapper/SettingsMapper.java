package com.example.taxifleet.mapper;

import com.example.taxifleet.dto.response.FinanceSettingResponse;
import com.example.taxifleet.dto.response.ScoringSettingResponse;
import com.example.taxifleet.entity.FinanceSetting;
import com.example.taxifleet.entity.ScoringSetting;

/** Transforme les entités de paramètres en DTO de réponse. */
public final class SettingsMapper {

    private SettingsMapper() {
    }

    public static ScoringSettingResponse toResponse(ScoringSetting setting) {
        return new ScoringSettingResponse(
                setting.getId(),
                setting.getCode(),
                setting.getLabel(),
                setting.getWeight(),
                setting.getDescription(),
                setting.getUpdatedAt());
    }

    public static FinanceSettingResponse toResponse(FinanceSetting setting) {
        return new FinanceSettingResponse(
                setting.getCommissionType().name(),
                setting.getCommissionValue(),
                setting.getCurrency(),
                setting.getTimezone(),
                setting.getUpdatedAt());
    }
}
