package com.example.taxifleet.service.impl;

import com.example.taxifleet.dto.request.AssignRideRequest;
import com.example.taxifleet.dto.response.CandidateResponse;
import com.example.taxifleet.dto.response.RideResponse;
import com.example.taxifleet.entity.AssignmentCandidate;
import com.example.taxifleet.entity.Driver;
import com.example.taxifleet.entity.DriverStatus;
import com.example.taxifleet.entity.Ride;
import com.example.taxifleet.entity.RideStatus;
import com.example.taxifleet.entity.RideStatusHistory;
import com.example.taxifleet.entity.ScoringSetting;
import com.example.taxifleet.entity.User;
import com.example.taxifleet.entity.Vehicle;
import com.example.taxifleet.entity.VehicleStatus;
import com.example.taxifleet.exception.BusinessException;
import com.example.taxifleet.exception.InvalidOperationException;
import com.example.taxifleet.exception.ResourceNotFoundException;
import com.example.taxifleet.mapper.RideMapper;
import com.example.taxifleet.repository.AssignmentCandidateRepository;
import com.example.taxifleet.repository.DriverRepository;
import com.example.taxifleet.repository.RideRepository;
import com.example.taxifleet.repository.RideStatusHistoryRepository;
import com.example.taxifleet.repository.ScoringSettingRepository;
import com.example.taxifleet.repository.UserRepository;
import com.example.taxifleet.repository.VehicleRepository;
import com.example.taxifleet.service.AssignmentService;
import com.example.taxifleet.util.CurrentUser;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Cœur métier de l'attribution automatique des courses.
 *
 * Éligibilité (toujours revérifiée côté serveur, même si Angular désactive les boutons) :
 *  1. chauffeur DISPONIBLE, non archivé, jamais SUSPENDU ;
 *  2. permis valide à la date de la course ;
 *  3. aucune course (ASSIGNEE / EN_COURS) qui chevauche le créneau ;
 *  4. véhicule associé DISPONIBLE (ni maintenance, ni hors service), non archivé ;
 *  5. capacité du véhicule ≥ nombre de passagers.
 *
 * Score : pondération configurable par l'ADMIN (scoring_settings), renormalisée
 * sur les critères disponibles. Sans GPS, les critères de distance/temps sont
 * ignorés — aucune position n'est inventée.
 */
@Service
public class AssignmentServiceImpl implements AssignmentService {

    /** Vitesse moyenne retenue sans GPS : 30 km/h → 1 km = 2 minutes. */
    private static final int MINUTES_PER_KM = 2;
    /** Durée minimale d'une course pour la détection de chevauchement. */
    private static final int MIN_DURATION_MINUTES = 30;
    /** Durée par défaut (60 min) si la distance est inconnue. */
    private static final int DEFAULT_DURATION_MINUTES = 60;
    /** Fenêtre « courses récentes » du score. */
    private static final int RECENT_WINDOW_DAYS = 7;
    /** 24 h d'inactivité donnent le meilleur score d'inactivité. */
    private static final int IDLE_HOURS_FOR_FULL_SCORE = 24;

    /** Poids par défaut documentés (somme = 1.0) si la base est vide. */
    private static final Map<String, BigDecimal> DEFAULT_WEIGHTS = Map.of(
            "DISTANCE", new BigDecimal("0.3000"),
            "PICKUP_TIME", new BigDecimal("0.2000"),
            "RECENT_RIDES", new BigDecimal("0.1500"),
            "IDLE_TIME", new BigDecimal("0.1500"),
            "LOAD_BALANCE", new BigDecimal("0.1000"),
            "VEHICLE_MATCH", new BigDecimal("0.1000"));

    /** Critères réellement utilisables sans GPS (les autres sont ignorés). */
    private static final List<String> USED_CODES =
            List.of("RECENT_RIDES", "IDLE_TIME", "LOAD_BALANCE", "VEHICLE_MATCH");

    private final RideRepository rideRepository;
    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;
    private final ScoringSettingRepository scoringSettingRepository;
    private final AssignmentCandidateRepository candidateRepository;
    private final RideStatusHistoryRepository historyRepository;
    private final UserRepository userRepository;

    public AssignmentServiceImpl(RideRepository rideRepository,
                                 DriverRepository driverRepository,
                                 VehicleRepository vehicleRepository,
                                 ScoringSettingRepository scoringSettingRepository,
                                 AssignmentCandidateRepository candidateRepository,
                                 RideStatusHistoryRepository historyRepository,
                                 UserRepository userRepository) {
        this.rideRepository = rideRepository;
        this.driverRepository = driverRepository;
        this.vehicleRepository = vehicleRepository;
        this.scoringSettingRepository = scoringSettingRepository;
        this.candidateRepository = candidateRepository;
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
    }

    // --- API publique ------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<CandidateResponse> getCandidates(Long rideId) {
        Ride ride = findRide(rideId);
        requireWaiting(ride);
        return toCandidateResponses(computeCandidates(ride));
    }

    @Override
    @Transactional
    public RideResponse assign(Long rideId, AssignRideRequest request) {
        // 1. Verrouiller la course : une seule attribution active à la fois
        Ride ride = rideRepository.findByIdForUpdate(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Course introuvable : " + rideId));
        requireWaiting(ride);

        // 2. Calculer les candidats éligibles classés
        List<ScoredCandidate> candidates = computeCandidates(ride);
        if (candidates.isEmpty()) {
            throw new InvalidOperationException(
                    "Aucun chauffeur éligible : vérifiez les permis, les statuts, "
                            + "la capacité des véhicules et les chevauchements de créneaux");
        }

        // 3. Verrouiller le chauffeur puis son véhicule choisis
        Driver driver = driverRepository.findByIdForUpdate(request.driverId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Chauffeur introuvable : " + request.driverId()));
        driverRepository.refresh(driver);

        ScoredCandidate selected = candidates.stream()
                .filter(candidate -> candidate.driver().getId().equals(driver.getId()))
                .findFirst()
                .orElseThrow(() -> new BusinessException(
                        "Ce chauffeur n'est pas éligible pour cette course"));

        Vehicle vehicle = driver.getVehicle(); // non nul : c'est un candidat
        if (request.vehicleId() != null && !request.vehicleId().equals(vehicle.getId())) {
            throw new BusinessException(
                    "Le véhicule doit être celui associé au chauffeur sélectionné");
        }
        vehicleRepository.findByIdForUpdate(vehicle.getId());
        vehicleRepository.refresh(vehicle);

        // 4. Revérifier l'éligibilité APRÈS verrouillage :
        //    une course concurrente a pu être attribuée entre-temps
        List<Ride> activeRides =
                rideRepository.findByStatusIn(List.of(RideStatus.ASSIGNEE, RideStatus.EN_COURS));
        if (!isEligible(driver, ride, activeRides)) {
            throw new InvalidOperationException(
                    "Ce chauffeur n'est plus éligible : une course concurrente "
                            + "vient d'être attribuée ou son statut a changé");
        }

        // 5. Dérogation : choisir un autre candidat que le premier exige un motif
        boolean override = selected.rank() > 1;
        String reason = request.overrideReason() == null
                ? null : request.overrideReason().trim();
        if (override && (reason == null || reason.isEmpty())) {
            throw new BusinessException(
                    "Choisir un autre candidat que le meilleur exige un motif de dérogation");
        }

        // 6. Écriture atomique : course attribuée + journal + historique
        ride.setDriver(driver);
        ride.setVehicle(vehicle);
        ride.setStatus(RideStatus.ASSIGNEE);
        ride.setAssignedAt(LocalDateTime.now());
        rideRepository.save(ride);

        User author = currentUser();
        for (ScoredCandidate candidate : candidates) {
            AssignmentCandidate journal = new AssignmentCandidate();
            journal.setRide(ride);
            journal.setDriver(candidate.driver());
            journal.setVehicle(candidate.vehicle());
            journal.setScore(candidate.score());
            journal.setCandidateRank(candidate.rank());
            journal.setExplanation(candidate.explanation());
            boolean isSelected = candidate.driver().getId().equals(driver.getId());
            journal.setSelected(isSelected);
            journal.setOverrideUsed(isSelected && override);
            if (isSelected && override) {
                journal.setOverrideReason(reason);
            }
            journal.setCreatedBy(author);
            candidateRepository.save(journal);
        }

        historyRepository.save(new RideStatusHistory(
                ride, RideStatus.EN_ATTENTE, RideStatus.ASSIGNEE,
                override ? "Dérogation : " + reason : "Attribution automatique",
                author));

        return RideMapper.toResponse(ride);
    }

    // --- Éligibilité -------------------------------------------------------

    /** Vrai si ce chauffeur (et son véhicule) sont éligibles à cette course. */
    private boolean isEligible(Driver driver, Ride ride, List<Ride> activeRides) {
        // 1. Statut et archivage du chauffeur (SUSPENDU est exclu par DISPONIBLE)
        if (driver.isArchived() || driver.getStatus() != DriverStatus.DISPONIBLE) {
            return false;
        }
        // 2. Permis valide à la date de la course
        if (driver.getLicenseExpiryDate().isBefore(ride.getScheduledAt().toLocalDate())) {
            return false;
        }
        // 3. Véhicule associé, disponible et assez spacieux
        Vehicle vehicle = driver.getVehicle();
        if (vehicle == null || vehicle.isArchived() || vehicle.getStatus() != VehicleStatus.DISPONIBLE) {
            return false;
        }
        if (vehicle.getCapacity() < ride.getPassengers()) {
            return false;
        }
        // 4. Aucun chevauchement avec une course déjà attribuée / en cours,
        //    pour ce chauffeur OU pour ce véhicule
        LocalDateTime start = ride.getScheduledAt();
        LocalDateTime end = start.plusMinutes(durationMinutes(ride));
        for (Ride other : activeRides) {
            if (other.getId().equals(ride.getId())) {
                continue;
            }
            boolean sameDriver = other.getDriver() != null
                    && other.getDriver().getId().equals(driver.getId());
            boolean sameVehicle = other.getVehicle() != null
                    && other.getVehicle().getId().equals(vehicle.getId());
            if (!sameDriver && !sameVehicle) {
                continue;
            }
            LocalDateTime otherStart = other.getScheduledAt();
            LocalDateTime otherEnd = otherStart.plusMinutes(durationMinutes(other));
            if (start.isBefore(otherEnd) && otherStart.isBefore(end)) {
                return false; // créneaux qui se chevauchent
            }
        }
        return true;
    }

    /**
     * Créneau estimé d'une course : durée = distance × 2 min (30 km/h),
     * bornée à 30 min ; 60 min par défaut si la distance est inconnue.
     */
    private long durationMinutes(Ride ride) {
        if (ride.getEstimatedDistanceKm() != null && ride.getEstimatedDistanceKm().signum() > 0) {
            long minutes = ride.getEstimatedDistanceKm().longValue() * MINUTES_PER_KM;
            return Math.max(minutes, MIN_DURATION_MINUTES);
        }
        return DEFAULT_DURATION_MINUTES;
    }

    // --- Score et classement -----------------------------------------------

    /** Liste des candidats éligibles, triés par score décroissant, avec rang. */
    private List<ScoredCandidate> computeCandidates(Ride ride) {
        List<Ride> activeRides =
                rideRepository.findByStatusIn(List.of(RideStatus.ASSIGNEE, RideStatus.EN_COURS));

        List<Driver> available = driverRepository.findAll(availableDriversSpecification());
        List<Driver> eligible = available.stream()
                .filter(driver -> isEligible(driver, ride, activeRides))
                .toList();
        if (eligible.isEmpty()) {
            return List.of();
        }

        // Données de score agrégées côté serveur (une requête par critère)
        List<Long> ids = eligible.stream().map(Driver::getId).toList();
        LocalDateTime now = LocalDateTime.now();
        Map<Long, Long> recentCounts = toCountMap(rideRepository.countFinishedSince(
                ids, RideStatus.TERMINEE, now.minusDays(RECENT_WINDOW_DAYS)));
        Map<Long, LocalDateTime> lastFinished = toDateTimeMap(
                rideRepository.lastFinishedAtByDriver(ids));
        Map<Long, Long> todayCounts = toCountMap(rideRepository.countScheduledBetween(
                ids, RideStatus.ANNULEE,
                now.toLocalDate().atStartOfDay(),
                now.toLocalDate().plusDays(1).atStartOfDay()));
        Map<String, BigDecimal> weights = loadWeights();

        // Score de chaque candidat
        List<ScoredCandidate> scored = new ArrayList<>();
        for (Driver driver : eligible) {
            scored.add(score(driver, ride, weights, recentCounts, lastFinished, todayCounts, now));
        }

        // Tri : meilleur score d'abord, puis identifiant (ordre stable)
        scored.sort((a, b) -> {
            int byScore = b.score().compareTo(a.score());
            return byScore != 0 ? byScore : Long.compare(a.driver().getId(), b.driver().getId());
        });

        // Attribution des rangs (1 = meilleur candidat)
        List<ScoredCandidate> ranked = new ArrayList<>(scored.size());
        for (int i = 0; i < scored.size(); i++) {
            ScoredCandidate candidate = scored.get(i);
            ranked.add(new ScoredCandidate(candidate.driver(), candidate.vehicle(),
                    candidate.score(), candidate.explanation(), i + 1));
        }
        return ranked;
    }

    /** Score pondéré entre 0 et 1 + explication lisible des critères. */
    private ScoredCandidate score(Driver driver, Ride ride,
                                  Map<String, BigDecimal> weights,
                                  Map<Long, Long> recentCounts,
                                  Map<Long, LocalDateTime> lastFinished,
                                  Map<Long, Long> todayCounts,
                                  LocalDateTime now) {
        Vehicle vehicle = driver.getVehicle();
        Long id = driver.getId();

        // Critère 1 : moins de courses récemment = mieux
        long recent = recentCounts.getOrDefault(id, 0L);
        double normRecent = 1.0 / (1.0 + recent);

        // Critère 2 : plus le chauffeur attend, mieux c'est (plafonné à 24 h)
        LocalDateTime last = lastFinished.get(id);
        double normIdle;
        if (last == null) {
            normIdle = 1.0; // jamais de course : score maximal
        } else {
            double idleHours = Math.max(0, Duration.between(last, now).toHours());
            normIdle = Math.min(idleHours / IDLE_HOURS_FOR_FULL_SCORE, 1.0);
        }

        // Critère 3 : charge du jour (moins de courses aujourd'hui = mieux)
        long today = todayCounts.getOrDefault(id, 0L);
        double normBalance = 1.0 / (1.0 + today);

        // Critère 4 : adéquation du véhicule (4 passagers sur 4 places = 1.0)
        double normVehicle = (double) ride.getPassengers() / vehicle.getCapacity();

        Map<String, Double> norms = new LinkedHashMap<>();
        norms.put("RECENT_RIDES", normRecent);
        norms.put("IDLE_TIME", normIdle);
        norms.put("LOAD_BALANCE", normBalance);
        norms.put("VEHICLE_MATCH", normVehicle);

        // Poids renormalisés sur les critères disponibles
        // (sans GPS : DISTANCE et PICKUP_TIME sont ignorés, sans invention de position)
        double totalWeight = 0;
        double totalScore = 0;
        List<String> parts = new ArrayList<>();
        for (String code : USED_CODES) {
            double weight = weights.getOrDefault(code, DEFAULT_WEIGHTS.get(code)).doubleValue();
            double norm = norms.get(code);
            totalWeight += weight;
            totalScore += weight * norm;
            parts.add(label(code) + " : " + formatScore(norm));
        }
        double finalScore = totalWeight > 0
                ? totalScore / totalWeight
                : norms.values().stream().mapToDouble(Double::doubleValue).average().orElse(0);

        String explanation = String.join(" | ", parts)
                + " (critères GPS ignorés : aucune position disponible)";
        if (explanation.length() > 1000) {
            explanation = explanation.substring(0, 1000);
        }

        return new ScoredCandidate(driver, vehicle,
                BigDecimal.valueOf(finalScore).setScale(4, RoundingMode.HALF_UP),
                explanation, 0);
    }

    // --- Utilitaires -------------------------------------------------------

    private Specification<Driver> availableDriversSpecification() {
        return (root, query, cb) -> cb.and(
                cb.isFalse(root.get("archived")),
                cb.equal(root.get("status"), DriverStatus.DISPONIBLE));
    }

    /** Poids effectifs : ceux de la base, complétés par les défauts manquants. */
    private Map<String, BigDecimal> loadWeights() {
        Map<String, BigDecimal> weights = new HashMap<>(DEFAULT_WEIGHTS);
        for (ScoringSetting setting : scoringSettingRepository.findAll()) {
            weights.put(setting.getCode(), setting.getWeight());
        }
        return weights;
    }

    private Map<Long, Long> toCountMap(List<Object[]> rows) {
        Map<Long, Long> result = new HashMap<>();
        for (Object[] row : rows) {
            result.put((Long) row[0], (Long) row[1]);
        }
        return result;
    }

    private Map<Long, LocalDateTime> toDateTimeMap(List<Object[]> rows) {
        Map<Long, LocalDateTime> result = new HashMap<>();
        for (Object[] row : rows) {
            result.put((Long) row[0], (LocalDateTime) row[1]);
        }
        return result;
    }

    private List<CandidateResponse> toCandidateResponses(List<ScoredCandidate> candidates) {
        return candidates.stream()
                .map(candidate -> new CandidateResponse(
                        RideMapper.driverSummary(candidate.driver()),
                        RideMapper.vehicleSummary(candidate.vehicle()),
                        candidate.score(),
                        candidate.rank(),
                        candidate.explanation()))
                .toList();
    }

    private String label(String code) {
        return switch (code) {
            case "RECENT_RIDES" -> "Courses récentes (7 j)";
            case "IDLE_TIME" -> "Inactivité";
            case "LOAD_BALANCE" -> "Charge du jour";
            case "VEHICLE_MATCH" -> "Adéquation véhicule";
            default -> code;
        };
    }

    private String formatScore(double value) {
        return String.format(Locale.FRANCE, "%.2f", value);
    }

    private void requireWaiting(Ride ride) {
        if (ride.getStatus() != RideStatus.EN_ATTENTE) {
            throw new InvalidOperationException(
                    "L'attribution n'est possible que pour une course en attente "
                            + "(statut actuel : " + ride.getStatus() + ")");
        }
    }

    private User currentUser() {
        return userRepository.findByUsername(CurrentUser.username())
                .orElseThrow(() -> new BusinessException("Utilisateur connecté introuvable"));
    }

    private Ride findRide(Long id) {
        return rideRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course introuvable : " + id));
    }

    /** Candidat calculé : entité chauffeur/véhicule + score + rang. */
    private record ScoredCandidate(Driver driver, Vehicle vehicle,
                                   BigDecimal score, String explanation, int rank) {
    }
}
