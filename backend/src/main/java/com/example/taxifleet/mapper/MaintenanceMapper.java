package com.example.taxifleet.mapper;

import com.example.taxifleet.dto.response.MaintenanceResponse;
import com.example.taxifleet.entity.MaintenanceTask;
import com.example.taxifleet.entity.Vehicle;

/** Transforme l'entité MaintenanceTask en DTO de réponse. */
public final class MaintenanceMapper {

    private MaintenanceMapper() {
    }

    public static MaintenanceResponse toResponse(MaintenanceTask task) {
        return new MaintenanceResponse(
                task.getId(),
                toVehicleSummary(task.getVehicle()),
                task.getTaskType().name(),
                task.getDescription(),
                task.getPlannedDate(),
                task.getStatus().name(),
                task.getCost(),
                task.getDoneDate(),
                task.getCreatedAt());
    }

    private static MaintenanceResponse.VehicleSummary toVehicleSummary(Vehicle vehicle) {
        if (vehicle == null) {
            return null;
        }
        return new MaintenanceResponse.VehicleSummary(
                vehicle.getId(),
                vehicle.getPlateNumber(),
                vehicle.getBrand(),
                vehicle.getModel());
    }
}
