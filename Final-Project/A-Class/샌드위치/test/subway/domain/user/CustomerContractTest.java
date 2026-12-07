package subway.domain.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import subway.domain.discount.Coupon;
import subway.domain.discount.NoDiscount;
import subway.exception.PointException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 리스코프 치환 원칙(LSP) 검사.
 * Customer 타입으로 다루는 코드(주문 서비스 등)가 회원·비회원 어느 쪽을 받아도
 * 똑같은 계약이 지켜지는지, 같은 검사를 두 하위 클래스에 그대로 돌려 확인한다.
 */
class CustomerContractTest {

    /** 검사 대상: 포인트를 쓸 수 없는 회원과 비회원 (같은 조건에서 비교) */
    private List<Customer> customers() {
        return List.of(new Member("m", "회원", 0), new Guest(1));
    }

    @Test
    @DisplayName("[LSP] 포인트 0 사용과 0 환불은 회원·비회원 모두 항상 허용된다")
    void zeroPointsAlwaysAllowed() {
        for (Customer c : customers()) {
            assertDoesNotThrow(() -> c.usePoints(0));
            assertDoesNotThrow(() -> c.refundPoints(0));
        }
    }

    @Test
    @DisplayName("[LSP] canUsePoints()가 false면 0보다 큰 사용은 회원·비회원 모두 PointException")
    void cannotUseWhenNotAllowed() {
        for (Customer c : customers()) {
            assertFalse(c.canUsePoints());
            assertThrows(PointException.class, () -> c.usePoints(1));
            assertThrows(PointException.class, () -> c.usePoints(-1));
        }
    }

    @Test
    @DisplayName("[LSP] 적립은 언제나 '등급 적립률 × 결제 금액'이며 0 이상이다")
    void earnFollowsGrade() {
        for (Customer c : customers()) {
            int expected = c.getGrade().calculatePoints(10_000);
            int earned = c.earnPoints(10_000);
            assertEquals(expected, earned);
            assertTrue(earned >= 0);
        }
    }

    @Test
    @DisplayName("[LSP] 쿠폰 조회는 회원·비회원 모두 예외 없이 동작한다 (비어 있으면 빈 목록)")
    void couponQueriesNeverFail() {
        Coupon stranger = new Coupon(new NoDiscount());
        for (Customer c : customers()) {
            assertTrue(c.getUsableCoupons().isEmpty());
            assertFalse(c.ownsCoupon(stranger));
        }
    }
}
