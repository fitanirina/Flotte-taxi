package com.example.taxifleet.repository;

import com.example.taxifleet.entity.Vehicle;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long>, JpaSpecificationExecutor<Vehicle> {

    boolean existsByPlateNumber(String plateNumber);

    boolean existsByPlateNumberAndIdNot(String plateNumber, Long id);

    /** Lecture verrouillée (SELECT … FOR UPDATE) pendant une attribution. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Vehicle v WHERE v.id = :id")
    Optional<Vehicle> findByIdForUpdate(@Param("id") Long id);

    /** Nombre de véhicules non archivés. */
    long countByArchivedFalse();

    /** Répartition des véhicules non archivés par statut. */
    @Query("SELECT v.status, COUNT(v) FROM Vehicle v WHERE v.archived = false GROUP BY v.status")
    List<Object[]> countByStatus();
}
