package com.example.taxifleet.repository;

import com.example.taxifleet.entity.Expense;
import com.example.taxifleet.entity.ExpenseCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByExpenseDateBetween(LocalDate from, LocalDate to);

    List<Expense> findAllByOrderByExpenseDateDesc();

    List<Expense> findByVehicleIdOrderByExpenseDateDesc(Long vehicleId);

    List<Expense> findByCategoryOrderByExpenseDateDesc(ExpenseCategory category);

    List<Expense> findByVehicleIdAndCategoryOrderByExpenseDateDesc(Long vehicleId, ExpenseCategory category);
}
