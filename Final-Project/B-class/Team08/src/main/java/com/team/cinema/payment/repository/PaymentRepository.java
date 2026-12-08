package com.team.cinema.payment.repository;

import com.team.cinema.payment.domain.Payment;

import java.util.Optional;

public interface PaymentRepository {

    void save(Payment payment);

    Optional<Payment> findById(Long id);

    Long nextId();
}