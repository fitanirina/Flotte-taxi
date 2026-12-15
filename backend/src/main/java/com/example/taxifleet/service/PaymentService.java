package com.example.taxifleet.service;

import com.example.taxifleet.dto.request.CreatePaymentRequest;
import com.example.taxifleet.dto.response.PageResponse;
import com.example.taxifleet.dto.response.PaymentResponse;
import com.example.taxifleet.entity.PaymentMethod;
import org.springframework.data.domain.Pageable;

/** Paiements enregistrés (saisie manuelle — aucune transaction externe). */
public interface PaymentService {

    /** Liste filtrée : course et/ou mode de paiement. */
    PageResponse<PaymentResponse> list(Long rideId, PaymentMethod method, Pageable pageable);

    /** Enregistrement d'un paiement reçu. */
    PaymentResponse create(CreatePaymentRequest request);
}
