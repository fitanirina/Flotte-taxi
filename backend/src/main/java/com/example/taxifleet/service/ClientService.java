package com.example.taxifleet.service;

import com.example.taxifleet.dto.request.CreateClientRequest;
import com.example.taxifleet.dto.request.UpdateClientRequest;
import com.example.taxifleet.dto.response.ClientResponse;
import com.example.taxifleet.dto.response.PageResponse;
import com.example.taxifleet.entity.ClientStatus;
import org.springframework.data.domain.Pageable;

public interface ClientService {

    /** Liste filtrée : recherche (nom, entreprise, téléphone, e-mail), statut. */
    PageResponse<ClientResponse> list(String q, ClientStatus status, Pageable pageable);

    ClientResponse get(Long id);

    ClientResponse create(CreateClientRequest request);

    ClientResponse update(Long id, UpdateClientRequest request);

    /** Désactivation logique du client (statut INACTIF). */
    void deactivate(Long id);

    ClientResponse restore(Long id);
}
