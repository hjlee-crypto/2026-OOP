package com.team.cinema.payment.method;

/** 추상성: 결제수단이 지켜야 하는 규약. 결제·환불 방식은 수단마다 다르다. */
public interface PaymentMethod {
    void pay(int amount);
    void refund(int amount);
    String getName();
}
