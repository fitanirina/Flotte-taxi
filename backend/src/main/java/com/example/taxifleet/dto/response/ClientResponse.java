package com.example.taxifleet.dto.response;

import java.time.LocalDateTime;

/** Données d'un client renvoyées par l'API. */
public record ClientResponse(
        Long id,
        String firstName,
        String lastName,
        String companyName,
        String phone,
        String email,
        String address,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        String sector,
        String notes) {
}
