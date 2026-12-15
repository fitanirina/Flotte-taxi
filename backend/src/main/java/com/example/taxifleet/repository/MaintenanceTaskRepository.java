package com.example.taxifleet.repository;

import com.example.taxifleet.entity.MaintenanceStatus;
import com.example.taxifleet.entity.MaintenanceTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaintenanceTaskRepository extends JpaRepository<MaintenanceTask, Long> {

    List<MaintenanceTask> findAllByOrderByPlannedDateAsc();

    List<MaintenanceTask> findByStatusOrderByPlannedDateAsc(MaintenanceStatus status);

    List<MaintenanceTask> findByVehicleIdOrderByPlannedDateAsc(Long vehicleId);

    List<MaintenanceTask> findByVehicleIdAndStatusOrderByPlannedDateAsc(Long vehicleId, MaintenanceStatus status);
}
