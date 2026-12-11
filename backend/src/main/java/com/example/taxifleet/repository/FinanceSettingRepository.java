package com.example.taxifleet.repository;

import com.example.taxifleet.entity.FinanceSetting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FinanceSettingRepository extends JpaRepository<FinanceSetting, Long> {
}
