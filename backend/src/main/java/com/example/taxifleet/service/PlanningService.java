package com.example.taxifleet.service;

import com.example.taxifleet.dto.response.PlanningConflictResponse;

import java.time.LocalDateTime;
import java.util.List;

/** Planning : détection des chevauchements de créneaux attribués. */
public interface PlanningService {

    /**
     * Conflits sur la période (facultative) : courses ASSIGNEE / EN_COURS
     * qui se chevauchent pour le même chauffeur ou le même véhicule.
     * Un utilisateur USER ne voit que les conflits de ses propres courses.
     */
    List<PlanningConflictResponse> conflicts(LocalDateTime from, LocalDateTime to);
}
