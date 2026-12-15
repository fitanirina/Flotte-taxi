package com.example.taxifleet.service.impl;

import com.example.taxifleet.dto.request.CreateDriverRequest;
import com.example.taxifleet.dto.request.LicenseFilter;
import com.example.taxifleet.dto.request.UpdateDriverRequest;
import com.example.taxifleet.dto.response.DriverResponse;
import com.example.taxifleet.dto.response.PageResponse;
import com.example.taxifleet.entity.Driver;
import com.example.taxifleet.entity.DriverStatus;
import com.example.taxifleet.entity.Vehicle;
import com.example.taxifleet.exception.ConflictException;
import com.example.taxifleet.exception.InvalidOperationException;
import com.example.taxifleet.exception.ResourceNotFoundException;
import com.example.taxifleet.mapper.DriverMapper;
import com.example.taxifleet.repository.DriverRepository;
import com.example.taxifleet.repository.VehicleRepository;
import com.example.taxifleet.service.DriverService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class DriverServiceImpl implements DriverService {

    /** Un permis expirant dans les 30 jours est signalé « bientôt expiré ». */
    private static final int LICENSE_SOON_DAYS = 30;

    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;

    public DriverServiceImpl(DriverRepository driverRepository, VehicleRepository vehicleRepository) {
        this.driverRepository = driverRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DriverResponse> list(String q, DriverStatus status, LicenseFilter license,
                                             Boolean archived, Pageable pageable) {
        // Par défaut, on n'affiche que les chauffeurs non archivés
        boolean includeArchived = Boolean.TRUE.equals(archived);

        Page<Driver> page = driverRepository.findAll(
                buildSearchSpecification(q, status, license, includeArchived), pageable);
        return PageResponse.of(page.map(DriverMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public DriverResponse get(Long id) {
        return DriverMapper.toResponse(findDriver(id));
    }

    @Override
    @Transactional
    public DriverResponse create(CreateDriverRequest request) {
        if (driverRepository.existsByLicenseNumber(request.licenseNumber())) {
            throw new ConflictException("Un chauffeur possède déjà ce numéro de permis");
        }
        Driver driver = new Driver();
        driver.setFirstName(request.firstName());
        driver.setLastName(request.lastName());
        driver.setPhone(request.phone());
        driver.setAddress(request.address());
        driver.setLicenseNumber(request.licenseNumber());
        driver.setLicenseExpiryDate(request.licenseExpiryDate());
        driver.setHireDate(request.hireDate());
        driver.setStatus(request.status() != null ? request.status() : DriverStatus.DISPONIBLE);
        driver.setPhotoUrl(request.photoUrl());
        driver.setSector(request.sector());
        driver.setLicenseCategory(request.licenseCategory());
        driver.setVehicle(findVehicleIfProvided(request.vehicleId()));
        driver.setArchived(false);

        Driver saved = driverRepository.save(driver);
        return DriverMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DriverResponse update(Long id, UpdateDriverRequest request) {
        Driver driver = findDriver(id);

        // Numéro de permis : unicité si modifié
        if (request.licenseNumber() != null
                && !request.licenseNumber().equals(driver.getLicenseNumber())
                && driverRepository.existsByLicenseNumberAndIdNot(request.licenseNumber(), id)) {
            throw new ConflictException("Un chauffeur possède déjà ce numéro de permis");
        }

        // Véhicule associé : doit exister et ne pas être déjà pris par un autre chauffeur
        if (request.vehicleId() != null) {
            Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable : " + request.vehicleId()));
            if (driverRepository.existsByVehicleIdAndIdNot(request.vehicleId(), id)) {
                throw new ConflictException("Ce véhicule est déjà associé à un autre chauffeur");
            }
            driver.setVehicle(vehicle);
        }

        if (request.firstName() != null) {
            driver.setFirstName(request.firstName());
        }
        if (request.lastName() != null) {
            driver.setLastName(request.lastName());
        }
        if (request.phone() != null) {
            driver.setPhone(request.phone());
        }
        if (request.address() != null) {
            driver.setAddress(request.address());
        }
        if (request.licenseNumber() != null) {
            driver.setLicenseNumber(request.licenseNumber());
        }
        if (request.licenseExpiryDate() != null) {
            driver.setLicenseExpiryDate(request.licenseExpiryDate());
        }
        if (request.hireDate() != null) {
            driver.setHireDate(request.hireDate());
        }
        if (request.photoUrl() != null) {
            driver.setPhotoUrl(request.photoUrl());
        }
        if (request.sector() != null) {
            driver.setSector(request.sector());
        }
        if (request.licenseCategory() != null) {
            driver.setLicenseCategory(request.licenseCategory());
        }

        Driver saved = driverRepository.save(driver);
        return DriverMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void archive(Long id) {
        Driver driver = findDriver(id);
        if (driver.isArchived()) {
            return; // déjà archivé : on ne fait rien (idempotent)
        }
        if (driver.getStatus() == DriverStatus.EN_COURSE) {
            throw new InvalidOperationException("Impossible d'archiver un chauffeur en cours de course");
        }
        driver.setArchived(true);
        driverRepository.save(driver);
    }

    @Override
    @Transactional
    public DriverResponse restore(Long id) {
        Driver driver = findDriver(id);
        driver.setArchived(false);
        Driver saved = driverRepository.save(driver);
        return DriverMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DriverResponse changeStatus(Long id, DriverStatus status) {
        Driver driver = findDriver(id);
        if (driver.isArchived()) {
            throw new InvalidOperationException("Ce chauffeur est archivé : restaurez-le avant de changer son statut");
        }
        driver.setStatus(status);
        Driver saved = driverRepository.save(driver);
        return DriverMapper.toResponse(saved);
    }

    // --- Recherche filtrée -------------------------------------------------

    private Specification<Driver> buildSearchSpecification(String q, DriverStatus status,
                                                           LicenseFilter license, boolean archived) {
        LocalDate today = LocalDate.now();

        // Filtre de validité du permis → intervalle de dates
        LocalDate expiryFrom = null;
        LocalDate expiryTo = null;
        if (license == LicenseFilter.EXPIRED) {
            expiryTo = today.minusDays(1);          // déjà expiré
        } else if (license == LicenseFilter.EXPIRING_SOON) {
            expiryFrom = today;                     // expire dans les 30 jours
            expiryTo = today.plusDays(LICENSE_SOON_DAYS);
        } else if (license == LicenseFilter.VALID) {
            expiryFrom = today.plusDays(LICENSE_SOON_DAYS + 1);
        }

        final LocalDate from = expiryFrom;
        final LocalDate to = expiryTo;
        final String searchText = (q == null || q.isBlank()) ? null : q.trim().toLowerCase();

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.equal(root.get("archived"), archived));

            if (searchText != null) {
                String pattern = "%" + searchText + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("firstName")), pattern),
                        cb.like(cb.lower(root.get("lastName")), pattern),
                        cb.like(cb.lower(root.get("phone")), pattern),
                        cb.like(cb.lower(root.get("licenseNumber")), pattern)));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("licenseExpiryDate"), from));
            }
            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("licenseExpiryDate"), to));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Driver findDriver(Long id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Chauffeur introuvable : " + id));
    }

    private Vehicle findVehicleIfProvided(Long vehicleId) {
        if (vehicleId == null) {
            return null;
        }
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable : " + vehicleId));
        if (driverRepository.existsByVehicleId(vehicleId)) {
            throw new ConflictException("Ce véhicule est déjà associé à un autre chauffeur");
        }
        return vehicle;
    }
}
