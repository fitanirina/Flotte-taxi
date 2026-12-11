package com.example.taxifleet.repository;

import com.example.taxifleet.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DriverRepository extends JpaRepository<Driver, Long>, JpaSpecificationExecutor<Driver> {

    boolean existsByLicenseNumber(String licenseNumber);

    boolean existsByLicenseNumberAndIdNot(String licenseNumber, Long id);

    /** Vrai si le véhicule est déjà associé à un autre chauffeur. */
    boolean existsByVehicleIdAndIdNot(Long vehicleId, Long id);

    boolean existsByVehicleId(Long vehicleId);
}
