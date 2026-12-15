package com.example.taxifleet.service;

import com.example.taxifleet.dto.request.CreateExpenseRequest;
import com.example.taxifleet.dto.response.ExpenseResponse;
import com.example.taxifleet.entity.ExpenseCategory;

import java.util.List;

/** Dépenses d'exploitation (saisie manuelle). */
public interface ExpenseService {

    /** Liste filtrée : véhicule et/ou catégorie. */
    List<ExpenseResponse> list(Long vehicleId, ExpenseCategory category);

    /** Enregistrement d'une dépense. */
    ExpenseResponse create(CreateExpenseRequest request);

    /** Suppression (correction) d'une dépense. */
    void delete(Long id);
}
