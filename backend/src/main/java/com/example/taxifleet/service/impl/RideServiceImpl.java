package com.example.taxifleet.service.impl;

import com.example.taxifleet.dto.request.CancelRideRequest;
import com.example.taxifleet.dto.request.CompleteRideRequest;
import com.example.taxifleet.dto.request.CreateRideRequest;
import com.example.taxifleet.dto.response.PageResponse;
import com.example.taxifleet.dto.response.RideDetailResponse;
import com.example.taxifleet.dto.response.RideResponse;
import com.example.taxifleet.entity.Client;
import com.example.taxifleet.entity.CommissionType;
import com.example.taxifleet.entity.Driver;
import com.example.taxifleet.entity.DriverStatus;
import com.example.taxifleet.entity.FinanceSetting;
import com.example.taxifleet.entity.MobileMoneyOperator;
import com.example.taxifleet.entity.PaymentMethod;
import com.example.taxifleet.entity.RideType;
import com.example.taxifleet.entity.Ride;
import com.example.taxifleet.entity.RideStatus;
import com.example.taxifleet.entity.RideStatusHistory;
import com.example.taxifleet.entity.User;
import com.example.taxifleet.entity.Vehicle;
import com.example.taxifleet.entity.VehicleHistory;
import com.example.taxifleet.entity.VehicleStatus;
import com.example.taxifleet.exception.BusinessException;
import com.example.taxifleet.exception.InvalidOperationException;
import com.example.taxifleet.exception.ResourceNotFoundException;
import com.example.taxifleet.mapper.RideMapper;
import com.example.taxifleet.repository.ClientRepository;
import com.example.taxifleet.repository.FinanceSettingRepository;
import com.example.taxifleet.repository.RideRepository;
import com.example.taxifleet.repository.RideStatusHistoryRepository;
import com.example.taxifleet.repository.UserRepository;
import com.example.taxifleet.repository.VehicleHistoryRepository;
import com.example.taxifleet.repository.VehicleRepository;
import com.example.taxifleet.repository.DriverRepository;
import com.example.taxifleet.service.RideService;
import com.example.taxifleet.util.CurrentUser;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class RideServiceImpl implements RideService {

    private final RideRepository rideRepository;
    private final RideStatusHistoryRepository historyRepository;
    private final ClientRepository clientRepository;
    private final UserRepository userRepository;
    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;
    private final VehicleHistoryRepository vehicleHistoryRepository;
    private final FinanceSettingRepository financeSettingRepository;

    public RideServiceImpl(RideRepository rideRepository,
                           RideStatusHistoryRepository historyRepository,
                           ClientRepository clientRepository,
                           UserRepository userRepository,
                           DriverRepository driverRepository,
                           VehicleRepository vehicleRepository,
                           VehicleHistoryRepository vehicleHistoryRepository,
                           FinanceSettingRepository financeSettingRepository) {
        this.rideRepository = rideRepository;
        this.historyRepository = historyRepository;
        this.clientRepository = clientRepository;
        this.userRepository = userRepository;
        this.driverRepository = driverRepository;
        this.vehicleRepository = vehicleRepository;
        this.vehicleHistoryRepository = vehicleHistoryRepository;
        this.financeSettingRepository = financeSettingRepository;
    }

    // --- Consultation ------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RideResponse> list(String q, RideStatus status, RideType rideType,
                                           Long clientId, Long driverId, Long vehicleId,
                                           LocalDateTime from, LocalDateTime to, Pageable pageable) {
        Page<Ride> page = rideRepository.findAll(
                buildSearchSpecification(q, status, rideType, clientId, driverId, vehicleId, from, to), pageable);
        return PageResponse.of(page.map(RideMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public RideDetailResponse get(Long id) {
        Ride ride = findRide(id);
        assertCanRead(ride);
        List<RideStatusHistory> history = historyRepository.findByRideIdOrderByChangedAtAsc(id);
        return RideMapper.toDetail(ride, history);
    }

    // --- Création ----------------------------------------------------------

    @Override
    @Transactional
    public RideResponse create(CreateRideRequest request) {
        Client client = clientRepository.findById(request.clientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable : " + request.clientId()));

        Ride ride = new Ride();
        ride.setReference(generateReference());
        ride.setClient(client);
        ride.setDepartureAddress(request.departureAddress());
        ride.setDestinationAddress(request.destinationAddress());
        ride.setEstimatedDistanceKm(request.estimatedDistanceKm());
        ride.setScheduledAt(request.scheduledAt());
        ride.setPassengers(request.passengers());
        ride.setEstimatedFare(request.estimatedFare());
        ride.setStatus(RideStatus.EN_ATTENTE);
        ride.setRideType(request.rideType() != null ? request.rideType() : RideType.COURSE_IMMEDIATE);
        ride.setCreatedBy(currentUser());

        Ride saved = rideRepository.save(ride);
        addHistory(saved, null, RideStatus.EN_ATTENTE, "Création de la course");
        return RideMapper.toResponse(saved);
    }

    // --- Cycle de vie ------------------------------------------------------

    @Override
    @Transactional
    public RideResponse start(Long id) {
        Ride ride = findRide(id);

        if (ride.getStatus() != RideStatus.ASSIGNEE) {
            throw new InvalidOperationException(
                    "Une course ne peut être démarrée que si elle est assignée (statut actuel : "
                            + ride.getStatus() + ")");
        }

        // Le chauffeur et le véhicule doivent être toujours valides au démarrage
        Driver driver = ride.getDriver();
        Vehicle vehicle = ride.getVehicle();
        if (driver == null || vehicle == null) {
            throw new InvalidOperationException("Cette course n'a pas de chauffeur ou de véhicule attribué");
        }
        if (driver.isArchived() || driver.getStatus() != DriverStatus.DISPONIBLE) {
            throw new InvalidOperationException("Le chauffeur attribué n'est plus disponible");
        }
        if (driver.getLicenseExpiryDate().isBefore(LocalDate.now())) {
            throw new InvalidOperationException("Le permis du chauffeur attribué est expiré");
        }
        if (vehicle.isArchived() || vehicle.getStatus() != VehicleStatus.DISPONIBLE) {
            throw new InvalidOperationException("Le véhicule attribué n'est plus disponible");
        }
        if (vehicle.getCapacity() < ride.getPassengers()) {
            throw new InvalidOperationException("Le véhicule attribué n'a pas assez de places");
        }

        LocalDateTime now = LocalDateTime.now();
        ride.setStatus(RideStatus.EN_COURS);
        ride.setStartedAt(now);

        driver.setStatus(DriverStatus.EN_COURSE);
        vehicle.setStatus(VehicleStatus.EN_COURSE);

        rideRepository.save(ride);
        driverRepository.save(driver);
        vehicleRepository.save(vehicle);
        addHistory(ride, RideStatus.ASSIGNEE, RideStatus.EN_COURS, null);
        return RideMapper.toResponse(ride);
    }

    @Override
    @Transactional
    public RideResponse complete(Long id, CompleteRideRequest request) {
        Ride ride = findRide(id);

        if (ride.getStatus() != RideStatus.EN_COURS) {
            throw new InvalidOperationException(
                    "Une course ne peut être achevée que si elle est en cours (statut actuel : "
                            + ride.getStatus() + ")");
        }

        BigDecimal finalFare = request.finalFare();
        BigDecimal commission = calculateCommission(finalFare);
        BigDecimal driverIncome = finalFare.subtract(commission).max(BigDecimal.ZERO);

        LocalDateTime now = LocalDateTime.now();
        ride.setStatus(RideStatus.TERMINEE);
        ride.setFinalFare(finalFare);
        ride.setSupplement(request.supplement() != null ? request.supplement() : BigDecimal.ZERO);
        ride.setDiscount(request.discount() != null ? request.discount() : BigDecimal.ZERO);
        ride.setCommissionAmount(commission);
        ride.setDriverIncome(driverIncome);
        ride.setActualDistanceKm(request.actualDistanceKm());

        // Paiement relevé à l'achèvement : Mobile Money exige un opérateur
        if (request.paymentMethod() == PaymentMethod.MOBILE_MONEY && request.paymentOperator() == null) {
            throw new BusinessException(
                    "Précisez l'opérateur Mobile Money (MVola, Orange Money ou Airtel Money)");
        }
        if (request.paymentOperator() != null && request.paymentMethod() != PaymentMethod.MOBILE_MONEY) {
            throw new BusinessException(
                    "Un opérateur Mobile Money n'est valable qu'avec le mode MOBILE_MONEY");
        }
        ride.setPaymentMethod(request.paymentMethod());
        ride.setPaymentOperator(request.paymentOperator());

        ride.setFinishedAt(now);

        // Libération des ressources
        Driver driver = ride.getDriver();
        Vehicle vehicle = ride.getVehicle();
        if (driver != null && driver.getStatus() == DriverStatus.EN_COURSE) {
            driver.setStatus(DriverStatus.DISPONIBLE);
            driverRepository.save(driver);
        }
        if (vehicle != null && vehicle.getStatus() == VehicleStatus.EN_COURSE) {
            vehicle.setStatus(VehicleStatus.DISPONIBLE);
            // Mise à jour du kilométrage si la distance réelle est connue
            if (request.actualDistanceKm() != null && request.actualDistanceKm().signum() > 0) {
                vehicle.setMileage(vehicle.getMileage().add(request.actualDistanceKm()));
                vehicleHistoryRepository.save(new VehicleHistory(
                        vehicle, VehicleStatus.EN_COURSE, VehicleStatus.DISPONIBLE,
                        vehicle.getMileage(), "Fin de course " + ride.getReference(),
                        CurrentUser.username()));
            }
            vehicleRepository.save(vehicle);
        }

        rideRepository.save(ride);
        addHistory(ride, RideStatus.EN_COURS, RideStatus.TERMINEE, "Course terminée");
        return RideMapper.toResponse(ride);
    }

    @Override
    @Transactional
    public RideResponse cancel(Long id, CancelRideRequest request) {
        Ride ride = findRide(id);

        if (ride.getStatus() == RideStatus.TERMINEE || ride.getStatus() == RideStatus.ANNULEE) {
            throw new InvalidOperationException(
                    "Une course terminée ou déjà annulée ne peut pas être annulée (statut actuel : "
                            + ride.getStatus() + ")");
        }

        RideStatus previous = ride.getStatus();
        boolean wasInProgress = previous == RideStatus.EN_COURS;

        ride.setStatus(RideStatus.ANNULEE);
        ride.setCancellationReason(request.reason().trim());
        ride.setCancelledAt(LocalDateTime.now());

        // Libération des ressources si la course avait été attribuée et démarrée
        Driver driver = ride.getDriver();
        Vehicle vehicle = ride.getVehicle();
        if (wasInProgress && driver != null
                && driver.getStatus() == DriverStatus.EN_COURSE) {
            driver.setStatus(DriverStatus.DISPONIBLE);
            driverRepository.save(driver);
        }
        if (wasInProgress && vehicle != null && vehicle.getStatus() == VehicleStatus.EN_COURSE) {
            vehicle.setStatus(VehicleStatus.DISPONIBLE);
            vehicleHistoryRepository.save(new VehicleHistory(
                    vehicle, VehicleStatus.EN_COURSE, VehicleStatus.DISPONIBLE,
                    vehicle.getMileage(), "Course " + ride.getReference() + " annulée",
                    CurrentUser.username()));
            vehicleRepository.save(vehicle);
        }

        rideRepository.save(ride);
        addHistory(ride, previous, RideStatus.ANNULEE, request.reason().trim());
        return RideMapper.toResponse(ride);
    }

    // --- Règles métier internes --------------------------------------------

    /**
     * Commission de la société calculée uniquement côté serveur
     * d'après finance_settings (pourcentage ou montant fixe).
     */
    private BigDecimal calculateCommission(BigDecimal finalFare) {
        FinanceSetting settings = financeSettingRepository
                .findById(FinanceSetting.SINGLETON_ID)
                .orElse(null);

        CommissionType type = settings != null ? settings.getCommissionType() : CommissionType.PERCENTAGE;
        BigDecimal value = settings != null ? settings.getCommissionValue() : BigDecimal.TEN;

        if (type == CommissionType.FIXED) {
            // Un montant fixe ne peut pas dépasser le montant de la course
            return value.min(finalFare).setScale(2, RoundingMode.HALF_UP);
        }
        return finalFare.multiply(value)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    private void addHistory(Ride ride, RideStatus previous, RideStatus next, String note) {
        historyRepository.save(new RideStatusHistory(
                ride, previous, next, note, currentUser()));
    }

    /** Utilisateur courant (auteur obligatoire des opérations importantes). */
    private User currentUser() {
        return userRepository.findByUsername(CurrentUser.username())
                .orElseThrow(() -> new BusinessException("Utilisateur connecté introuvable"));
    }

    /** Un utilisateur USER ne consulte que ses propres courses. */
    private void assertCanRead(Ride ride) {
        if (CurrentUser.hasRole("USER")
                && (ride.getCreatedBy() == null
                || !ride.getCreatedBy().getUsername().equals(CurrentUser.username()))) {
            throw new AccessDeniedException("Vous ne pouvez consulter que vos propres courses");
        }
    }

    /**
     * Génère une référence unique du type C-2026-000123.
     * En cas de collision (créations simultanées), on passe au suivant ;
     * la contrainte d'unicité en base reste la dernière protection.
     */
    private String generateReference() {
        String prefix = "C-" + LocalDate.now().getYear() + "-";
        long base = rideRepository.count() + 1;
        for (int i = 0; i < 100; i++) {
            String candidate = prefix + String.format("%06d", base + i);
            if (!rideRepository.existsByReference(candidate)) {
                return candidate;
            }
        }
        throw new BusinessException("Impossible de générer une référence de course");
    }

    private Ride findRide(Long id) {
        return rideRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course introuvable : " + id));
    }

    // --- Recherche filtrée -------------------------------------------------

    private Specification<Ride> buildSearchSpecification(String q, RideStatus status, RideType rideType,
                                                         Long clientId, Long driverId, Long vehicleId,
                                                         LocalDateTime from, LocalDateTime to) {
        final String searchText = (q == null || q.isBlank()) ? null : q.trim().toLowerCase();

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (searchText != null) {
                String pattern = "%" + searchText + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("reference")), pattern),
                        cb.like(cb.lower(root.get("departureAddress")), pattern),
                        cb.like(cb.lower(root.get("destinationAddress")), pattern)));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (rideType != null) {
                predicates.add(cb.equal(root.get("rideType"), rideType));
            }
            if (clientId != null) {
                predicates.add(cb.equal(root.get("client").get("id"), clientId));
            }
            if (driverId != null) {
                predicates.add(cb.equal(root.get("driver").get("id"), driverId));
            }
            if (vehicleId != null) {
                predicates.add(cb.equal(root.get("vehicle").get("id"), vehicleId));
            }
            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("scheduledAt"), from));
            }
            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("scheduledAt"), to));
            }

            // Un utilisateur USER ne voit que les courses qu'il a créées
            if (CurrentUser.hasRole("USER")) {
                predicates.add(cb.equal(root.get("createdBy").get("username"), CurrentUser.username()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
