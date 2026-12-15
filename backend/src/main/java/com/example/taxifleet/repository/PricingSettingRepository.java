package com.example.taxifleet.repository;

import com.example.taxifleet.entity.PricingSetting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PricingSettingRepository extends JpaRepository<PricingSetting, Long> {
}
