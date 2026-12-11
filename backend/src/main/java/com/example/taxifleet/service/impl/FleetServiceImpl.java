package com.example.taxifleet.service.impl;

import com.example.taxifleet.dto.response.AvailabilityResponse;
import com.example.taxifleet.entity.Driver;
import com.example.taxifleet.entity.Ride;
import com.example.taxifleet.entity.Vehicle;
import com.example.taxifleet.repository.DriverRepository;
import com.example.taxifleet.repository.RideRepository;
import com.example.taxifleet.repository.VehicleRepository;
import com.example.taxifleet.service.FleetService;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Vue de disponibilité : non archivés + dernière course passée. */
@Service
public class FleetServiceImpl implements FleetService {

    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;
    private final RideRepository rideRepository;

    public FleetServiceImpl(DriverRepository driverRepository,
                            VehicleRepository vehicleRepository,
                            RideRepository rideRepository) {
        this.driverRepository = driverRepository;
        this.vehicleRepository = vehicleRepository;
        this.rideRepository = rideRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AvailabilityResponse getAvailability() {
        List<Driver> drivers = driverRepository.findAll(nonArchived(), Sort.by("id"));
        List<Vehicle> vehicles = vehicleRepository.findAll(nonArchived(), Sort.by("id"));

        List<AvailabilityResponse.DriverItem> driverItems = new ArrayList<>();
        for (Driver driver : drivers) {
            driverItems.add(new AvailabilityResponse.DriverItem(
                    driver.getId(),
                    (driver.getFirstName() + " " + driver.getLastName()).trim(),
                    driver.getStatus().name(),
                    driver.getLicenseNumber(),
                    driver.getLicenseExpiryDate(),
                    rideRepository.findTopByDriverIdOrderByScheduledAtDesc(driver.getId())
                            .map(Ride::getScheduledAt)
                            .orElse(null)));
        }

        List<AvailabilityResponse.VehicleItem> vehicleItems = new ArrayList<>();
        for (Vehicle vehicle : vehicles) {
            vehicleItems.add(new AvailabilityResponse.VehicleItem(
                    vehicle.getId(),
                    vehicle.getRegistrationPlate(),
                    vehicle.getBrand(),
                    vehicle.getModel(),
                    vehicle.getStatus().name(),
                    vehicle.getMileage(),
                    rideRepository.findTopByVehicleIdOrderByScheduledAtDesc(vehicle.getId())
                            .map(Ride::getScheduledAt)
                            .orElse(null)));
        }

        return new AvailabilityResponse(driverItems, vehicleItems, LocalDateTime.now());
    }

    /** Spécification « non archivé », réutilisable pour tout type d'entité. */
    private static <T> Specification<T> nonArchived() {
        return (root, query, cb) -> cb.isFalse(root.get("archived"));
    }
}
