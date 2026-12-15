package com.example.taxifleet.service.impl;

import com.example.taxifleet.dto.response.PlanningConflictResponse;
import com.example.taxifleet.entity.Ride;
import com.example.taxifleet.entity.RideStatus;
import com.example.taxifleet.repository.RideRepository;
import com.example.taxifleet.service.PlanningService;
import com.example.taxifleet.util.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Détection de conflits de planning.
 * Règles identiques à l'attribution (AssignmentServiceImpl) :
 * durée = distance × 2 min (30 km/h), minimum 30 min,
 * 60 min si la distance est inconnue — aucune position GPS inventée.
 */
@Service
public class PlanningServiceImpl implements PlanningService {

    /** Vitesse moyenne retenue sans GPS : 30 km/h → 1 km = 2 minutes. */
    private static final int MINUTES_PER_KM = 2;
    /** Durée minimale d'une course pour la détection de chevauchement. */
    private static final int MIN_DURATION_MINUTES = 30;
    /** Durée par défaut (60 min) si la distance est inconnue. */
    private static final int DEFAULT_DURATION_MINUTES = 60;

    private final RideRepository rideRepository;

    public PlanningServiceImpl(RideRepository rideRepository) {
        this.rideRepository = rideRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanningConflictResponse> conflicts(LocalDateTime from, LocalDateTime to) {
        LocalDateTime startBound = from != null ? from : LocalDateTime.of(1970, 1, 1, 0, 0);
        LocalDateTime endBound = to != null ? to : LocalDateTime.of(2999, 12, 31, 23, 59);

        // Courses attribuées (mêmes statuts que la détection d'éligibilité)
        List<Ride> rides = rideRepository
                .findByStatusIn(List.of(RideStatus.ASSIGNEE, RideStatus.EN_COURS))
                .stream()
                .filter(r -> !r.getScheduledAt().isBefore(startBound)
                        && !r.getScheduledAt().isAfter(endBound))
                // Un USER ne voit que ses propres courses
                .filter(r -> !CurrentUser.hasRole("USER")
                        || (r.getCreatedBy() != null
                            && CurrentUser.username().equals(r.getCreatedBy().getUsername())))
                .sorted(Comparator.comparing(Ride::getScheduledAt))
                .toList();

        List<PlanningConflictResponse> conflicts = new ArrayList<>();
        for (int i = 0; i < rides.size(); i++) {
            Ride a = rides.get(i);
            LocalDateTime aStart = a.getScheduledAt();
            LocalDateTime aEnd = aStart.plusMinutes(durationMinutes(a));
            for (int j = i + 1; j < rides.size(); j++) {
                Ride b = rides.get(j);
                LocalDateTime bStart = b.getScheduledAt();
                // Les courses sont triées : stoppe dès qu'il n'y a plus de chevauchement possible
                if (!bStart.isBefore(aEnd)) {
                    break;
                }
                LocalDateTime bEnd = bStart.plusMinutes(durationMinutes(b));
                if (!aStart.isBefore(bEnd)) {
                    continue;
                }

                boolean sameDriver = a.getDriver() != null && b.getDriver() != null
                        && a.getDriver().getId().equals(b.getDriver().getId());
                boolean sameVehicle = a.getVehicle() != null && b.getVehicle() != null
                        && a.getVehicle().getId().equals(b.getVehicle().getId());
                if (!sameDriver && !sameVehicle) {
                    continue;
                }

                String type = sameDriver && sameVehicle ? "BOTH"
                        : sameDriver ? "DRIVER" : "VEHICLE";
                LocalDateTime overlapStart = aStart.isAfter(bStart) ? aStart : bStart;
                LocalDateTime overlapEnd = aEnd.isBefore(bEnd) ? aEnd : bEnd;

                conflicts.add(new PlanningConflictResponse(
                        type,
                        toSlot(a),
                        toSlot(b),
                        overlapStart,
                        overlapEnd));
            }
        }
        conflicts.sort(Comparator.comparing(PlanningConflictResponse::overlapStart));
        return conflicts;
    }

    /** Créneau estimé — même formule que l'attribution. */
    private long durationMinutes(Ride ride) {
        if (ride.getEstimatedDistanceKm() != null && ride.getEstimatedDistanceKm().signum() > 0) {
            long minutes = ride.getEstimatedDistanceKm().longValue() * MINUTES_PER_KM;
            return Math.max(minutes, MIN_DURATION_MINUTES);
        }
        return DEFAULT_DURATION_MINUTES;
    }

    private PlanningConflictResponse.RideSlot toSlot(Ride ride) {
        String driverLabel = ride.getDriver() != null
                ? ride.getDriver().getFirstName() + " " + ride.getDriver().getLastName()
                : null;
        String plate = ride.getVehicle() != null ? ride.getVehicle().getPlateNumber() : null;
        return new PlanningConflictResponse.RideSlot(
                ride.getId(),
                ride.getReference(),
                driverLabel,
                plate,
                ride.getScheduledAt(),
                ride.getScheduledAt().plusMinutes(durationMinutes(ride)),
                ride.getStatus().name());
    }
}
