package com.example.taxifleet.repository;

import com.example.taxifleet.entity.Ride;
import com.example.taxifleet.entity.RideStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RideRepository extends JpaRepository<Ride, Long>, JpaSpecificationExecutor<Ride> {

    boolean existsByReference(String reference);

    /** Courses dont le statut est dans la liste (ex. ASSIGNEE / EN_COURS pour la détection de chevauchement). */
    List<Ride> findByStatusIn(Collection<RideStatus> statuses);

    /**
     * Lecture verrouillée (SELECT … FOR UPDATE) : empêche deux attributions
     * concurrentes de modifier la même course.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Ride r WHERE r.id = :id")
    Optional<Ride> findByIdForUpdate(@Param("id") Long id);

    /** Dernière course planifiée d'un chauffeur (vue « disponibilité »). */
    Optional<Ride> findTopByDriverIdOrderByScheduledAtDesc(Long driverId);

    /** Dernière course planifiée d'un véhicule (vue « disponibilité »). */
    Optional<Ride> findTopByVehicleIdOrderByScheduledAtDesc(Long vehicleId);

    // --- Agrégats pour le score d'attribution (calculés par le serveur) ---

    /** Nombre de courses terminées par chauffeur depuis une date donnée. */
    @Query("""
            SELECT r.driver.id, COUNT(r) FROM Ride r
            WHERE r.driver.id IN :ids AND r.status = :status AND r.finishedAt >= :since
            GROUP BY r.driver.id""")
    List<Object[]> countFinishedSince(@Param("ids") List<Long> ids,
                                      @Param("status") RideStatus status,
                                      @Param("since") LocalDateTime since);

    /** Date de fin de la dernière course terminée, par chauffeur. */
    @Query("""
            SELECT r.driver.id, MAX(r.finishedAt) FROM Ride r
            WHERE r.driver.id IN :ids AND r.finishedAt IS NOT NULL
            GROUP BY r.driver.id""")
    List<Object[]> lastFinishedAtByDriver(@Param("ids") List<Long> ids);

    /** Nombre de courses programmées dans une journée, par chauffeur (hors un statut à exclure). */
    @Query("""
            SELECT r.driver.id, COUNT(r) FROM Ride r
            WHERE r.driver.id IN :ids AND r.status <> :excludedStatus
              AND r.scheduledAt >= :dayStart AND r.scheduledAt < :dayEnd
            GROUP BY r.driver.id""")
    List<Object[]> countScheduledBetween(@Param("ids") List<Long> ids,
                                         @Param("excludedStatus") RideStatus excludedStatus,
                                         @Param("dayStart") LocalDateTime dayStart,
                                         @Param("dayEnd") LocalDateTime dayEnd);

    // --- Agrégats pour les statistiques (revenus / activité / flotte) ------

    /** Lignes des courses terminées dans une période (tous les montants pour les agrégats). */
    @Query("""
            SELECT r.finishedAt, r.finalFare, r.commissionAmount, r.driverIncome,
                   r.driver.id, r.driver.firstName, r.driver.lastName,
                   r.vehicle.id, r.vehicle.plateNumber
            FROM Ride r
            WHERE r.status = :status AND r.finishedAt >= :from AND r.finishedAt < :to""")
    List<Object[]> finishedRideRows(@Param("status") RideStatus status,
                                    @Param("from") LocalDateTime from,
                                    @Param("to") LocalDateTime to);

    /** Répartition des courses par statut sur une période (programmées). */
    @Query("""
            SELECT r.status, COUNT(r) FROM Ride r
            WHERE r.scheduledAt >= :from AND r.scheduledAt < :to
            GROUP BY r.status""")
    List<Object[]> countRidesByStatusBetween(@Param("from") LocalDateTime from,
                                             @Param("to") LocalDateTime to);

    /** Nombre de courses attribuées par chauffeur sur une période (du plus actif au moins actif). */
    @Query("""
            SELECT r.driver.id, r.driver.firstName, r.driver.lastName, COUNT(r)
            FROM Ride r
            WHERE r.scheduledAt >= :from AND r.scheduledAt < :to AND r.driver IS NOT NULL
            GROUP BY r.driver.id, r.driver.firstName, r.driver.lastName
            ORDER BY COUNT(r) DESC""")
    List<Object[]> countRidesByDriverBetween(@Param("from") LocalDateTime from,
                                             @Param("to") LocalDateTime to);

    /** Total des courses (programmées) sur une période. */
    @Query("""
            SELECT COUNT(r) FROM Ride r
            WHERE r.scheduledAt >= :from AND r.scheduledAt < :to""")
    long countRidesBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    /** Total des courses ayant un statut donné sur une période (statut programmé). */
    @Query("""
            SELECT COUNT(r) FROM Ride r
            WHERE r.status = :status AND r.scheduledAt >= :from AND r.scheduledAt < :to""")
    long countRidesWithStatusBetween(@Param("status") RideStatus status,
                                     @Param("from") LocalDateTime from,
                                     @Param("to") LocalDateTime to);

    /** Distance réelle parcourue + nombre de courses ayant une distance mesurée. */
    @Query("""
            SELECT COALESCE(SUM(r.actualDistanceKm), 0), COUNT(r.actualDistanceKm)
            FROM Ride r WHERE r.finishedAt >= :from AND r.finishedAt < :to""")
    List<Object[]> distanceTotalsBetween(@Param("from") LocalDateTime from,
                                         @Param("to") LocalDateTime to);

    /** Nombre de véhicules différents ayant servi à au moins une course sur la période. */
    @Query("""
            SELECT COUNT(DISTINCT r.vehicle.id) FROM Ride r
            WHERE r.vehicle IS NOT NULL AND r.scheduledAt >= :from AND r.scheduledAt < :to""")
    long countDistinctVehiclesBetween(@Param("from") LocalDateTime from,
                                      @Param("to") LocalDateTime to);
}
