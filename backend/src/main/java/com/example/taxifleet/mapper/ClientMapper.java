package com.example.taxifleet.mapper;

import com.example.taxifleet.dto.response.ClientResponse;
import com.example.taxifleet.entity.Client;

/** Transforme l'entité Client en DTO de réponse. */
public final class ClientMapper {

    private ClientMapper() {
    }

    public static ClientResponse toResponse(Client client) {
        return new ClientResponse(
                client.getId(),
                client.getFirstName(),
                client.getLastName(),
                client.getCompanyName(),
                client.getPhone(),
                client.getEmail(),
                client.getAddress(),
                client.getStatus().name(),
                client.getCreatedAt(),
                client.getUpdatedAt(),
                client.getSector(), client.getNotes());
    }
}
