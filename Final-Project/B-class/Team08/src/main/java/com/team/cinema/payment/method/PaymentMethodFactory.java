package com.team.cinema.payment.method;

import org.springframework.stereotype.Component;

/** 요청 값으로 결제수단 객체를 만든다. 새 수단 = 하위 클래스 추가 + 여기 한 줄. */
@Component
public class PaymentMethodFactory {
    private final PointWallet wallet;

    public PaymentMethodFactory(PointWallet wallet) { this.wallet = wallet; }

    public PaymentMethod create(String type, int installmentMonths) {
        return switch (type == null ? "CARD" : type) {
            case "CARD" -> new CardPayment(installmentMonths);
            case "POINT" -> new PointPayment(wallet);
            default -> throw new IllegalArgumentException("지원하지 않는 결제수단입니다: " + type);
        };
    }
}
