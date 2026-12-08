package com.team.cinema.payment.service;

import com.team.cinema.payment.domain.FareBreakdown;
import com.team.cinema.payment.domain.Payment;
import com.team.cinema.payment.method.PaymentMethod;
import com.team.cinema.payment.repository.PaymentRepository;

/** 결제수단으로 승인한 뒤 결제 기록을 남긴다. 어떤 수단인지는 알 필요가 없다. */
public class PaymentService {
    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public Payment pay(FareBreakdown fare, PaymentMethod method) {
        method.pay(fare.getTotalPrice());   // 다형성
        Payment payment = new Payment(paymentRepository.nextId(), fare, method);
        paymentRepository.save(payment);
        return payment;
    }
}
