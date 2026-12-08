package com.team.cinema.payment.repository;

import com.team.cinema.payment.domain.Payment;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryPaymentRepository implements PaymentRepository {

    private final Map<Long, Payment> payments =
            new ConcurrentHashMap<>();

    private final AtomicLong sequence = new AtomicLong(1);

    @Override
    public void save(Payment payment) {
        payments.put(payment.getId(), payment);
    }

    @Override
    public Optional<Payment> findById(Long id) {
        return Optional.ofNullable(payments.get(id));
    }

    @Override
    public Long nextId() {
        return sequence.getAndIncrement();
    }
}