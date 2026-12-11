package com.example.taxifleet.service.impl;

import com.example.taxifleet.dto.response.AvailabilityResponse;
import com.example.taxifleet.dto.response.DriverResponse;
import com.example.taxifleet.dto.response.VehicleResponse;
import com.example.taxifleet.entity.Driver;
import com.example.taxifleet.entity.Vehicle;
import com.example.taxifleet.mapper.DriverMapper;
import com.example.taxifleet.mapper.VehicleMapper;
import com.example.taxifleet.repository.DriverRepository;
import com.example.taxifleet.repository.VehicleRepository;
import com.example.taxifleet.service.FleetService;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FleetServiceImpl implements FleetService {

    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;

    public FleetServiceImpl(DriverRepository driverRepository, VehicleRepository vehicleRepository) {
        this.driverRepository = driverRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AvailabilityResponse getAvailability() {
        List<DriverResponse> drivers = driverRepository.findAll(nonArchived(), Sort.by("lastName"))
                .stream()
                .map(DriverMapper::toResponse)
                .toList();

        List<VehicleResponse> vehicles = vehicleRepository.findAll(nonArchived(), Sort.by("plateNumber"))
                .stream()
                .map(VehicleMapper::toResponse)
                .toList();

        return new AvailabilityResponse(drivers, vehicles, LocalDateTime.now());
    }

    /** Filtrage des éléments archivés (chauffeurs et véhicules ont le même champ). */
    private <T> Specification<T> nonArchived() {
        return (root, query, cb) -> cb.isFalse(root.get("archived"));
    }
}
