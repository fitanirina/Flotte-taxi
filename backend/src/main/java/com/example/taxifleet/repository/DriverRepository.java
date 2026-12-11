package com.example.taxifleet.repository;

import com.example.taxifleet.entity.Driver;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DriverRepository extends JpaRepository<Driver, Long>, JpaSpecificationExecutor<Driver> {

    boolean existsByLicenseNumber(String licenseNumber);

    boolean existsByLicenseNumberAndIdNot(String licenseNumber, Long id);

    /** Vrai si le véhicule est déjà associé à un autre chauffeur. */
    boolean existsByVehicleIdAndIdNot(Long vehicleId, Long id);

    boolean existsByVehicleId(Long vehicleId);

    /**
     * Lecture verrouillée (SELECT … FOR UPDATE) pendant une attribution :
     * serialise les attributions concurrentes portant sur le même chauffeur.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Driver d WHERE d.id = :id")
    Optional<Driver> findByIdForUpdate(@Param("id") Long id);
}
