package com.team.cinema.payment.method;

/** 상속성: 모든 결제수단에 공통인 금액 검사를 담당한다. 수단별 승인 방식은 approve()가 정한다. */
public abstract class ValidatedPaymentMethod implements PaymentMethod {
    @Override
    public final void pay(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("결제 금액은 0원보다 커야 합니다.");
        approve(amount);
    }

    protected abstract void approve(int amount);
}
