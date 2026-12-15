package com.example.taxifleet.service.impl;

import com.example.taxifleet.dto.request.CreateVehicleRequest;
import com.example.taxifleet.dto.request.UpdateVehicleRequest;
import com.example.taxifleet.dto.response.PageResponse;
import com.example.taxifleet.dto.response.VehicleHistoryResponse;
import com.example.taxifleet.dto.response.VehicleResponse;
import com.example.taxifleet.entity.Vehicle;
import com.example.taxifleet.entity.VehicleHistory;
import com.example.taxifleet.entity.VehicleStatus;
import com.example.taxifleet.exception.ConflictException;
import com.example.taxifleet.exception.InvalidOperationException;
import com.example.taxifleet.exception.ResourceNotFoundException;
import com.example.taxifleet.mapper.VehicleMapper;
import com.example.taxifleet.repository.VehicleHistoryRepository;
import com.example.taxifleet.repository.VehicleRepository;
import com.example.taxifleet.service.VehicleService;
import com.example.taxifleet.util.CurrentUser;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleHistoryRepository historyRepository;

    public VehicleServiceImpl(VehicleRepository vehicleRepository,
                             VehicleHistoryRepository historyRepository) {
        this.vehicleRepository = vehicleRepository;
        this.historyRepository = historyRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<VehicleResponse> list(String q, VehicleStatus status,
                                              Boolean archived, Pageable pageable) {
        boolean includeArchived = Boolean.TRUE.equals(archived);
        Page<Vehicle> page = vehicleRepository.findAll(
                buildSearchSpecification(q, status, includeArchived), pageable);
        return PageResponse.of(page.map(VehicleMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse get(Long id) {
        return VehicleMapper.toResponse(findVehicle(id));
    }

    @Override
    @Transactional
    public VehicleResponse create(CreateVehicleRequest request) {
        if (vehicleRepository.existsByPlateNumber(request.plateNumber())) {
            throw new ConflictException("Un véhicule possède déjà cette immatriculation");
        }
        Vehicle vehicle = new Vehicle();
        vehicle.setPlateNumber(request.plateNumber());
        vehicle.setBrand(request.brand());
        vehicle.setModel(request.model());
        vehicle.setModelYear(request.modelYear());
        vehicle.setCapacity(request.capacity());
        vehicle.setMileage(request.mileage() != null ? request.mileage() : BigDecimal.ZERO);
        vehicle.setStatus(request.status() != null ? request.status() : VehicleStatus.DISPONIBLE);
        vehicle.setInServiceDate(request.inServiceDate());
        vehicle.setMaintenanceNotes(request.maintenanceNotes());
        vehicle.setFuelType(request.fuelType());
        vehicle.setColor(request.color());
        vehicle.setInsuranceExpiry(request.insuranceExpiry());
        vehicle.setInspectionExpiry(request.inspectionExpiry());
        vehicle.setArchived(false);

        Vehicle saved = vehicleRepository.save(vehicle);
        return VehicleMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public VehicleResponse update(Long id, UpdateVehicleRequest request) {
        Vehicle vehicle = findVehicle(id);

        // Immatriculation : unicité si modifiée
        if (request.plateNumber() != null
                && !request.plateNumber().equals(vehicle.getPlateNumber())
                && vehicleRepository.existsByPlateNumberAndIdNot(request.plateNumber(), id)) {
            throw new ConflictException("Un véhicule possède déjà cette immatriculation");
        }

        // Kilométrage : toute variation est journalisée
        boolean mileageChanged = request.mileage() != null
                && !request.mileage().equals(vehicle.getMileage());
        BigDecimal oldMileage = vehicle.getMileage();

        if (request.plateNumber() != null) {
            vehicle.setPlateNumber(request.plateNumber());
        }
        if (request.brand() != null) {
            vehicle.setBrand(request.brand());
        }
        if (request.model() != null) {
            vehicle.setModel(request.model());
        }
        if (request.modelYear() != null) {
            vehicle.setModelYear(request.modelYear());
        }
        if (request.capacity() != null) {
            vehicle.setCapacity(request.capacity());
        }
        if (request.mileage() != null) {
            vehicle.setMileage(request.mileage());
        }
        if (request.inServiceDate() != null) {
            vehicle.setInServiceDate(request.inServiceDate());
        }
        if (request.maintenanceNotes() != null) {
            vehicle.setMaintenanceNotes(request.maintenanceNotes());
        }
        if (request.fuelType() != null) {
            vehicle.setFuelType(request.fuelType());
        }
        if (request.color() != null) {
            vehicle.setColor(request.color());
        }
        if (request.insuranceExpiry() != null) {
            vehicle.setInsuranceExpiry(request.insuranceExpiry());
        }
        if (request.inspectionExpiry() != null) {
            vehicle.setInspectionExpiry(request.inspectionExpiry());
        }

        Vehicle saved = vehicleRepository.save(vehicle);

        if (mileageChanged) {
            historyRepository.save(new VehicleHistory(
                    saved, saved.getStatus(), saved.getStatus(), saved.getMileage(),
                    "Mise à jour du kilométrage : " + oldMileage + " → " + saved.getMileage() + " km",
                    CurrentUser.username()));
        }
        return VehicleMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void archive(Long id) {
        Vehicle vehicle = findVehicle(id);
        if (vehicle.isArchived()) {
            return; // déjà archivé : on ne fait rien (idempotent)
        }
        if (vehicle.getStatus() == VehicleStatus.EN_COURSE) {
            throw new InvalidOperationException("Impossible d'archiver un véhicule en cours de course");
        }
        vehicle.setArchived(true);
        vehicleRepository.save(vehicle);
    }

    @Override
    @Transactional
    public VehicleResponse restore(Long id) {
        Vehicle vehicle = findVehicle(id);
        vehicle.setArchived(false);
        Vehicle saved = vehicleRepository.save(vehicle);
        return VehicleMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public VehicleResponse changeStatus(Long id, VehicleStatus status, String note) {
        Vehicle vehicle = findVehicle(id);
        if (vehicle.isArchived()) {
            throw new InvalidOperationException("Ce véhicule est archivé : restaurez-le avant de changer son statut");
        }

        VehicleStatus previousStatus = vehicle.getStatus();
        vehicle.setStatus(status);
        Vehicle saved = vehicleRepository.save(vehicle);

        // Une ligne d'historique à chaque changement réel de statut
        if (previousStatus != status) {
            historyRepository.save(new VehicleHistory(
                    saved, previousStatus, status, saved.getMileage(),
                    note != null && !note.isBlank() ? note : "Changement de statut",
                    CurrentUser.username()));
        }
        return VehicleMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleHistoryResponse> history(Long id) {
        findVehicle(id); // vérifie que le véhicule existe
        return historyRepository.findByVehicleIdOrderByChangedAtDesc(id).stream()
                .map(VehicleMapper::toHistoryResponse)
                .toList();
    }

    // --- Recherche filtrée -------------------------------------------------

    private Specification<Vehicle> buildSearchSpecification(String q, VehicleStatus status, boolean archived) {
        final String searchText = (q == null || q.isBlank()) ? null : q.trim().toLowerCase();

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("archived"), archived));

            if (searchText != null) {
                String pattern = "%" + searchText + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("plateNumber")), pattern),
                        cb.like(cb.lower(root.get("brand")), pattern),
                        cb.like(cb.lower(root.get("model")), pattern)));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Vehicle findVehicle(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable : " + id));
    }
}
