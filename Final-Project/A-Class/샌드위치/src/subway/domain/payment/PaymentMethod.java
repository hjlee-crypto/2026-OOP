package subway.domain.payment;

import java.io.Serializable;

/**
 * 결제 수단 규약. OrderService는 카드인지 간편결제인지 모르고 pay()만 호출한다 (다형성).
 * 실제 결제 연동은 하지 않는 시뮬레이션이다.
 */
public interface PaymentMethod extends Serializable {

    String getName();

    /** 남은 한도나 잔액 등 현재 상태 안내 문구 */
    String getStatus();

    /** 결제 실패 시 PaymentException */
    void pay(int amount);

    void refund(int amount);
}
