package subway.domain.order;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import subway.domain.discount.NoDiscount;
import subway.domain.menu.Drink;
import subway.domain.payment.CardPayment;
import subway.domain.user.Customer;
import subway.domain.user.Member;
import subway.exception.InvalidOrderStateException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderStateTest {

    private Order order;

    @BeforeEach
    void setUp() {
        Customer customer = new Member("test", "테스트", 0);
        order = new Order(1, customer, List.of(new Drink("콜라", 2_000)), 2_000, new NoDiscount(),
                0, 0, 2_000, new CardPayment("1111", 100_000), DiningOption.TAKE_OUT, null);
    }

    @Test
    @DisplayName("접수 → 제조 중 → 완료 순서로 진행된다")
    void normalFlow() {
        assertEquals("접수", order.getStateName());
        order.startPreparing();
        assertEquals("제조 중", order.getStateName());
        order.complete();
        assertEquals("완료", order.getStateName());
        assertTrue(order.isFinished());
    }

    @Test
    @DisplayName("접수 상태에서는 취소할 수 있다")
    void cancelWhenReceived() {
        order.cancel();
        assertEquals("취소", order.getStateName());
        assertTrue(order.isFinished());
    }

    @Test
    @DisplayName("제조 중인 주문은 취소할 수 없다")
    void cannotCancelWhilePreparing() {
        order.startPreparing();
        assertThrows(InvalidOrderStateException.class, order::cancel);
        assertEquals("제조 중", order.getStateName());
    }

    @Test
    @DisplayName("접수 상태에서 바로 완료할 수 없다")
    void cannotCompleteWithoutPreparing() {
        assertThrows(InvalidOrderStateException.class, order::complete);
        assertFalse(order.isFinished());
    }

    @Test
    @DisplayName("완료된 주문은 어떤 상태로도 바꿀 수 없다")
    void completedIsFinal() {
        order.startPreparing();
        order.complete();
        assertThrows(InvalidOrderStateException.class, order::cancel);
        assertThrows(InvalidOrderStateException.class, order::startPreparing);
    }
}
