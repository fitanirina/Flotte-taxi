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
}
