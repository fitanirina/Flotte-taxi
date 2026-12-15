package com.example.taxifleet.mapper;

import com.example.taxifleet.dto.response.DriverResponse;
import com.example.taxifleet.entity.Driver;
import com.example.taxifleet.entity.Vehicle;

/** Transforme l'entité Driver en DTO de réponse. */
public final class DriverMapper {

    private DriverMapper() {
    }

    public static DriverResponse toResponse(Driver driver) {
        return new DriverResponse(
                driver.getId(),
                driver.getFirstName(),
                driver.getLastName(),
                driver.getPhone(),
                driver.getAddress(),
                driver.getLicenseNumber(),
                driver.getLicenseExpiryDate(),
                driver.getHireDate(),
                driver.getStatus().name(),
                driver.getPhotoUrl(),
                driver.isArchived(),
                toVehicleSummary(driver.getVehicle()),
                driver.getCreatedAt(),
                driver.getUpdatedAt(),
                driver.getSector(), driver.getLicenseCategory());
    }

    private static DriverResponse.VehicleSummary toVehicleSummary(Vehicle vehicle) {
        if (vehicle == null) {
            return null;
        }
        return new DriverResponse.VehicleSummary(
                vehicle.getId(),
                vehicle.getPlateNumber(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getCapacity(),
                vehicle.getStatus().name());
    }
}
