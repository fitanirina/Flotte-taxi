package com.example.taxifleet.repository;

import com.example.taxifleet.entity.RideStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RideStatusHistoryRepository extends JpaRepository<RideStatusHistory, Long> {

    /** Historique chronologique (du plus ancien au plus récent) d'une course. */
    List<RideStatusHistory> findByRideIdOrderByChangedAtAsc(Long rideId);
}
