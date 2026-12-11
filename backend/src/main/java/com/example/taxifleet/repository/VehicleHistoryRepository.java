package com.example.taxifleet.repository;

import com.example.taxifleet.entity.VehicleHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleHistoryRepository extends JpaRepository<VehicleHistory, Long> {

    /** Historique complet d'un véhicule, du plus récent au plus ancien. */
    List<VehicleHistory> findByVehicleIdOrderByChangedAtDesc(Long vehicleId);
}
