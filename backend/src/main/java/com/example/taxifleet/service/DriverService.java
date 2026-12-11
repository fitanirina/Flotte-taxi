package com.example.taxifleet.service;

import com.example.taxifleet.dto.request.CreateDriverRequest;
import com.example.taxifleet.dto.request.LicenseFilter;
import com.example.taxifleet.dto.request.UpdateDriverRequest;
import com.example.taxifleet.dto.response.DriverResponse;
import com.example.taxifleet.dto.response.PageResponse;
import com.example.taxifleet.entity.DriverStatus;
import org.springframework.data.domain.Pageable;

public interface DriverService {

    /** Liste filtrée : recherche texte, statut, validité du permis, archivé ou non. */
    PageResponse<DriverResponse> list(String q, DriverStatus status, LicenseFilter license,
                                      Boolean archived, Pageable pageable);

    DriverResponse get(Long id);

    DriverResponse create(CreateDriverRequest request);

    DriverResponse update(Long id, UpdateDriverRequest request);

    /** Archivage logique (pas de suppression physique). */
    void archive(Long id);

    DriverResponse restore(Long id);

    DriverResponse changeStatus(Long id, DriverStatus status);
}
