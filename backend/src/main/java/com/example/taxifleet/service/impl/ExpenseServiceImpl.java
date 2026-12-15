package com.example.taxifleet.service.impl;

import com.example.taxifleet.dto.request.CreateExpenseRequest;
import com.example.taxifleet.dto.response.ExpenseResponse;
import com.example.taxifleet.entity.Expense;
import com.example.taxifleet.entity.ExpenseCategory;
import com.example.taxifleet.entity.User;
import com.example.taxifleet.entity.Vehicle;
import com.example.taxifleet.exception.BusinessException;
import com.example.taxifleet.exception.ResourceNotFoundException;
import com.example.taxifleet.mapper.ExpenseMapper;
import com.example.taxifleet.repository.ExpenseRepository;
import com.example.taxifleet.repository.UserRepository;
import com.example.taxifleet.repository.VehicleRepository;
import com.example.taxifleet.service.ExpenseService;
import com.example.taxifleet.util.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Dépenses d'exploitation — saisie manuelle, calculs côté serveur. */
@Service
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    public ExpenseServiceImpl(ExpenseRepository expenseRepository,
                              VehicleRepository vehicleRepository,
                              UserRepository userRepository) {
        this.expenseRepository = expenseRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponse> list(Long vehicleId, ExpenseCategory category) {
        List<Expense> expenses;
        if (vehicleId != null && category != null) {
            expenses = expenseRepository.findByVehicleIdAndCategoryOrderByExpenseDateDesc(vehicleId, category);
        } else if (vehicleId != null) {
            expenses = expenseRepository.findByVehicleIdOrderByExpenseDateDesc(vehicleId);
        } else if (category != null) {
            expenses = expenseRepository.findByCategoryOrderByExpenseDateDesc(category);
        } else {
            expenses = expenseRepository.findAllByOrderByExpenseDateDesc();
        }
        return expenses.stream().map(ExpenseMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public ExpenseResponse create(CreateExpenseRequest request) {
        Expense expense = new Expense();
        if (request.vehicleId() != null) {
            Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Véhicule introuvable : " + request.vehicleId()));
            expense.setVehicle(vehicle);
        }
        expense.setCategory(request.category());
        expense.setAmount(request.amount());
        expense.setExpenseDate(request.expenseDate());
        expense.setDescription(blankToNull(request.description()));
        expense.setRecordedBy(currentUser());
        return ExpenseMapper.toResponse(expenseRepository.save(expense));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!expenseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Dépense introuvable : " + id);
        }
        expenseRepository.deleteById(id);
    }

    private User currentUser() {
        return userRepository.findByUsername(CurrentUser.username())
                .orElseThrow(() -> new BusinessException("Utilisateur connecté introuvable"));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
