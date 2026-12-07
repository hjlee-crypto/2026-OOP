package subway.domain.payment;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import subway.exception.PaymentException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentTest {

    @Test
    @DisplayName("간편결제는 잔액이 부족하면 실패하고 잔액은 그대로다")
    void insufficientBalance() {
        MobilePayment pay = new MobilePayment("서브웨이페이", 5_000);
        assertThrows(PaymentException.class, () -> pay.pay(6_000));
        assertEquals(5_000, pay.getBalance());
    }

    @Test
    @DisplayName("결제·환불·충전 결과가 잔액에 누적된다")
    void balanceAccumulates() {
        MobilePayment pay = new MobilePayment("서브웨이페이", 10_000);
        pay.pay(3_000);
        pay.pay(2_000);
        assertEquals(5_000, pay.getBalance());
        pay.refund(2_000);
        pay.charge(10_000);
        assertEquals(17_000, pay.getBalance());
    }

    @Test
    @DisplayName("충전 금액은 1원 이상, 최대 충전 금액 이하")
    void chargeLimits() {
        MobilePayment pay = new MobilePayment("서브웨이페이", 0);
        assertThrows(PaymentException.class, () -> pay.charge(0));
        assertThrows(PaymentException.class, () -> pay.charge(Rechargeable.MAX_CHARGE_AMOUNT + 1));
    }

    @Test
    @DisplayName("카드는 한도를 넘으면 실패하고, 충전할 수 없는 결제 수단이다")
    void cardLimit() {
        CardPayment card = new CardPayment("1234", 10_000);
        card.pay(8_000);
        assertThrows(PaymentException.class, () -> card.pay(3_000));
        assertFalse(card instanceof Rechargeable);
        assertTrue(new MobilePayment("페이", 0) instanceof Rechargeable);
    }
}
