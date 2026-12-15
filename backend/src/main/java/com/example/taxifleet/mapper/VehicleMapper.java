package com.example.taxifleet.mapper;

import com.example.taxifleet.dto.response.VehicleHistoryResponse;
import com.example.taxifleet.dto.response.VehicleResponse;
import com.example.taxifleet.entity.Vehicle;
import com.example.taxifleet.entity.VehicleHistory;

/** Transforme les entités Vehicle / VehicleHistory en DTO de réponse. */
public final class VehicleMapper {

    private VehicleMapper() {
    }

    public static VehicleResponse toResponse(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getPlateNumber(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getModelYear(),
                vehicle.getCapacity(),
                vehicle.getMileage(),
                vehicle.getStatus().name(),
                vehicle.getInServiceDate(),
                vehicle.getMaintenanceNotes(),
                vehicle.isArchived(),
                vehicle.getCreatedAt(),
                vehicle.getUpdatedAt(),
                vehicle.getFuelType() != null ? vehicle.getFuelType().name() : null,
                vehicle.getColor(),
                vehicle.getInsuranceExpiry(),
                vehicle.getInspectionExpiry());
    }

    public static VehicleHistoryResponse toHistoryResponse(VehicleHistory history) {
        return new VehicleHistoryResponse(
                history.getId(),
                history.getPreviousStatus() == null ? null : history.getPreviousStatus().name(),
                history.getNewStatus().name(),
                history.getMileage(),
                history.getNote(),
                history.getChangedAt(),
                history.getChangedBy());
    }
}
