package com.example.taxifleet.repository;

import com.example.taxifleet.entity.ScoringSetting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScoringSettingRepository extends JpaRepository<ScoringSetting, Long> {
}
