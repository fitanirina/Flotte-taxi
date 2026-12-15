package com.example.taxifleet.repository;

import com.example.taxifleet.entity.Payment;
import com.example.taxifleet.entity.PaymentMethod;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Page<Payment> findByRideId(Long rideId, Pageable pageable);

    Page<Payment> findByMethod(PaymentMethod method, Pageable pageable);

    Page<Payment> findByRideIdAndMethod(Long rideId, PaymentMethod method, Pageable pageable);
}
