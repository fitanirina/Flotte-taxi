package com.example.taxifleet.controller.rest;

import com.example.taxifleet.dto.request.CreateExpenseRequest;
import com.example.taxifleet.dto.response.ExpenseResponse;
import com.example.taxifleet.entity.ExpenseCategory;
import com.example.taxifleet.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Dépenses d'exploitation — réservées à l'ADMIN et au MANAGER. */
@RestController
@RequestMapping("/api/v1/expenses")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    /** GET /api/v1/expenses?vehicleId=&category= */
    @GetMapping
    public ResponseEntity<List<ExpenseResponse>> list(
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) ExpenseCategory category) {
        return ResponseEntity.ok(expenseService.list(vehicleId, category));
    }

    /** POST /api/v1/expenses */
    @PostMapping
    public ResponseEntity<ExpenseResponse> create(@Valid @RequestBody CreateExpenseRequest request) {
        return ResponseEntity.ok(expenseService.create(request));
    }

    /** DELETE /api/v1/expenses/{id} — correction d'une saisie. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        expenseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
