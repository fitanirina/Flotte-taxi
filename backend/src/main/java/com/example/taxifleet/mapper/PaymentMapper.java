package com.example.taxifleet.mapper;

import com.example.taxifleet.dto.response.PaymentResponse;
import com.example.taxifleet.entity.Payment;

/** Transforme l'entité Payment en DTO de réponse. */
public final class PaymentMapper {

    private PaymentMapper() {
    }

    public static PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                new PaymentResponse.RideSummary(
                        payment.getRide().getId(),
                        payment.getRide().getReference()),
                payment.getAmount(),
                payment.getMethod().name(),
                payment.getOperator() != null ? payment.getOperator().name() : null,
                payment.getReference(),
                payment.getReceivedAt(),
                payment.getNotes(),
                payment.getRecordedBy() != null ? payment.getRecordedBy().getUsername() : null,
                payment.getCreatedAt());
    }
}
