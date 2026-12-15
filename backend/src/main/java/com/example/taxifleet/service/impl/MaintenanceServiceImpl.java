package com.example.taxifleet.service.impl;

import com.example.taxifleet.dto.request.CompleteMaintenanceRequest;
import com.example.taxifleet.dto.request.CreateMaintenanceRequest;
import com.example.taxifleet.dto.response.MaintenanceResponse;
import com.example.taxifleet.entity.MaintenanceStatus;
import com.example.taxifleet.entity.MaintenanceTask;
import com.example.taxifleet.entity.MaintenanceType;
import com.example.taxifleet.entity.Vehicle;
import com.example.taxifleet.exception.BusinessException;
import com.example.taxifleet.exception.InvalidOperationException;
import com.example.taxifleet.exception.ResourceNotFoundException;
import com.example.taxifleet.mapper.MaintenanceMapper;
import com.example.taxifleet.repository.MaintenanceTaskRepository;
import com.example.taxifleet.repository.VehicleRepository;
import com.example.taxifleet.service.MaintenanceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** Plan de maintenance : planifier → démarrer → terminer. */
@Service
public class MaintenanceServiceImpl implements MaintenanceService {

    private final MaintenanceTaskRepository maintenanceTaskRepository;
    private final VehicleRepository vehicleRepository;

    public MaintenanceServiceImpl(MaintenanceTaskRepository maintenanceTaskRepository,
                                  VehicleRepository vehicleRepository) {
        this.maintenanceTaskRepository = maintenanceTaskRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceResponse> list(Long vehicleId, MaintenanceStatus status) {
        List<MaintenanceTask> tasks;
        if (vehicleId != null && status != null) {
            tasks = maintenanceTaskRepository.findByVehicleIdAndStatusOrderByPlannedDateAsc(vehicleId, status);
        } else if (vehicleId != null) {
            tasks = maintenanceTaskRepository.findByVehicleIdOrderByPlannedDateAsc(vehicleId);
        } else if (status != null) {
            tasks = maintenanceTaskRepository.findByStatusOrderByPlannedDateAsc(status);
        } else {
            tasks = maintenanceTaskRepository.findAllByOrderByPlannedDateAsc();
        }
        return tasks.stream().map(MaintenanceMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public MaintenanceResponse create(CreateMaintenanceRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Véhicule introuvable : " + request.vehicleId()));
        MaintenanceTask task = new MaintenanceTask();
        task.setVehicle(vehicle);
        task.setTaskType(request.taskType());
        task.setDescription(blankToNull(request.description()));
        task.setPlannedDate(request.plannedDate());
        task.setStatus(MaintenanceStatus.PLANIFIEE);
        return MaintenanceMapper.toResponse(maintenanceTaskRepository.save(task));
    }

    @Override
    @Transactional
    public MaintenanceResponse start(Long id) {
        MaintenanceTask task = findTask(id);
        if (task.getStatus() != MaintenanceStatus.PLANIFIEE) {
            throw new InvalidOperationException(
                    "Seule une intervention planifiée peut être démarrée (statut actuel : "
                            + task.getStatus() + ")");
        }
        task.setStatus(MaintenanceStatus.EN_COURS);
        return MaintenanceMapper.toResponse(maintenanceTaskRepository.save(task));
    }

    @Override
    @Transactional
    public MaintenanceResponse complete(Long id, CompleteMaintenanceRequest request) {
        MaintenanceTask task = findTask(id);
        if (task.getStatus() == MaintenanceStatus.TERMINEE) {
            throw new InvalidOperationException("Cette intervention est déjà terminée");
        }
        task.setStatus(MaintenanceStatus.TERMINEE);
        task.setDoneDate(request.doneDate() != null ? request.doneDate() : LocalDate.now());
        if (request.cost() != null) {
            task.setCost(request.cost());
        }
        return MaintenanceMapper.toResponse(maintenanceTaskRepository.save(task));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        MaintenanceTask task = findTask(id);
        if (task.getStatus() == MaintenanceStatus.TERMINEE) {
            throw new BusinessException(
                    "Une intervention terminée ne peut pas être supprimée (historique conservé)");
        }
        maintenanceTaskRepository.delete(task);
    }

    private MaintenanceTask findTask(Long id) {
        return maintenanceTaskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Intervention introuvable : " + id));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
