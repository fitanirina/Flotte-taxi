package com.example.taxifleet.controller.rest;

import com.example.taxifleet.dto.request.CreatePaymentRequest;
import com.example.taxifleet.dto.response.PageResponse;
import com.example.taxifleet.dto.response.PaymentResponse;
import com.example.taxifleet.entity.PaymentMethod;
import com.example.taxifleet.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Paiements reçus — ENREGISTREMENT MANUEL UNIQUEMENT.
 * Aucune transaction externe n'est effectuée ni simulée.
 */
@RestController
@RequestMapping("/api/v1/payments")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DISPATCHER')")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /** GET /api/v1/payments?rideId=&method= — liste paginée. */
    @GetMapping
    public ResponseEntity<PageResponse<PaymentResponse>> list(
            @RequestParam(required = false) Long rideId,
            @RequestParam(required = false) PaymentMethod method,
            @PageableDefault(size = 20, sort = "receivedAt") Pageable pageable) {
        return ResponseEntity.ok(paymentService.list(rideId, method, pageable));
    }

    /** POST /api/v1/payments — enregistrer un paiement reçu. */
    @PostMapping
    public ResponseEntity<PaymentResponse> create(@Valid @RequestBody CreatePaymentRequest request) {
        return ResponseEntity.ok(paymentService.create(request));
    }
}
