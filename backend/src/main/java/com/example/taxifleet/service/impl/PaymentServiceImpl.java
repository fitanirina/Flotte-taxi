package com.example.taxifleet.service.impl;

import com.example.taxifleet.dto.request.CreatePaymentRequest;
import com.example.taxifleet.dto.response.PageResponse;
import com.example.taxifleet.dto.response.PaymentResponse;
import com.example.taxifleet.entity.MobileMoneyOperator;
import com.example.taxifleet.entity.Payment;
import com.example.taxifleet.entity.PaymentMethod;
import com.example.taxifleet.entity.Ride;
import com.example.taxifleet.entity.User;
import com.example.taxifleet.exception.BusinessException;
import com.example.taxifleet.exception.ResourceNotFoundException;
import com.example.taxifleet.mapper.PaymentMapper;
import com.example.taxifleet.repository.PaymentRepository;
import com.example.taxifleet.repository.RideRepository;
import com.example.taxifleet.repository.UserRepository;
import com.example.taxifleet.service.PaymentService;
import com.example.taxifleet.util.CurrentUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Enregistrement manuel des paiements reçus.
 * Règles : Mobile Money exige un opérateur ; un opérateur n'est valable
 * qu'avec MOBILE_MONEY. Aucune transaction externe n'est effectuée.
 */
@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final RideRepository rideRepository;
    private final UserRepository userRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              RideRepository rideRepository,
                              UserRepository userRepository) {
        this.paymentRepository = paymentRepository;
        this.rideRepository = rideRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PaymentResponse> list(Long rideId, PaymentMethod method, Pageable pageable) {
        Page<Payment> page;
        if (rideId != null && method != null) {
            page = paymentRepository.findByRideIdAndMethod(rideId, method, pageable);
        } else if (rideId != null) {
            page = paymentRepository.findByRideId(rideId, pageable);
        } else if (method != null) {
            page = paymentRepository.findByMethod(method, pageable);
        } else {
            page = paymentRepository.findAll(pageable);
        }
        return PageResponse.of(page.map(PaymentMapper::toResponse));
    }

    @Override
    @Transactional
    public PaymentResponse create(CreatePaymentRequest request) {
        if (request.method() == PaymentMethod.MOBILE_MONEY && request.operator() == null) {
            throw new BusinessException(
                    "Précisez l'opérateur Mobile Money (MVola, Orange Money ou Airtel Money)");
        }
        if (request.operator() != null && request.method() != PaymentMethod.MOBILE_MONEY) {
            throw new BusinessException(
                    "Un opérateur Mobile Money n'est valable qu'avec le mode MOBILE_MONEY");
        }

        Ride ride = rideRepository.findById(request.rideId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Course introuvable : " + request.rideId()));

        Payment payment = new Payment();
        payment.setRide(ride);
        payment.setAmount(request.amount());
        payment.setMethod(request.method());
        payment.setOperator(request.operator());
        payment.setReference(blankToNull(request.reference()));
        payment.setReceivedAt(request.receivedAt());
        payment.setNotes(blankToNull(request.notes()));
        payment.setRecordedBy(currentUser());

        return PaymentMapper.toResponse(paymentRepository.save(payment));
    }

    private User currentUser() {
        return userRepository.findByUsername(CurrentUser.username())
                .orElseThrow(() -> new BusinessException("Utilisateur connecté introuvable"));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
