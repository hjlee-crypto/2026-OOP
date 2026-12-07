package subway.domain.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import subway.domain.discount.Coupon;
import subway.domain.discount.NoDiscount;
import subway.exception.PointException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomerTest {

    @Test
    @DisplayName("포인트는 1,000P 이상 보유해야 사용할 수 있다")
    void minimumPoints() {
        Member customer = new Member("a", "가", 900);
        assertFalse(customer.canUsePoints());
        assertThrows(PointException.class, () -> customer.usePoints(500));
        assertEquals(900, customer.getPoints());
    }

    @Test
    @DisplayName("보유 포인트보다 많이 사용할 수 없다")
    void cannotOveruse() {
        Member customer = new Member("a", "가", 2_000);
        assertThrows(PointException.class, () -> customer.usePoints(3_000));
        customer.usePoints(1_500);
        assertEquals(500, customer.getPoints());
    }

    @Test
    @DisplayName("등급 적립률로 적립되고, 누적 결제 금액에 따라 등급이 오른다")
    void earnAndUpgrade() {
        Member customer = new Member("a", "가", 0);
        assertEquals(100, customer.earnPoints(10_000)); // 브론즈 1%
        assertEquals(MembershipGrade.BRONZE, customer.getGrade());

        customer.earnPoints(20_000); // 누적 30,000 → 실버
        assertEquals(MembershipGrade.SILVER, customer.getGrade());
        assertEquals(300, customer.earnPoints(10_000)); // 실버 3%
    }

    @Test
    @DisplayName("사용한 쿠폰은 사용 가능 목록에서 빠진다")
    void usableCoupons() {
        Member customer = new Member("a", "가", 0);
        Coupon coupon = new Coupon(new NoDiscount());
        customer.issueCoupon(coupon);
        assertEquals(1, customer.getUsableCoupons().size());
        coupon.use();
        assertTrue(customer.getUsableCoupons().isEmpty());
        assertTrue(customer.ownsCoupon(coupon));
    }

    @Test
    @DisplayName("비회원은 혜택이 없다: 등급 NONE(적립 0%), 포인트 0, 쿠폰 없음")
    void guestHasNoBenefits() {
        Customer guest = new Guest(1); // 부모 타입으로 다뤄도 비회원 규칙이 적용된다 (다형성)
        assertFalse(guest.isMember());
        assertEquals(MembershipGrade.NONE, guest.getGrade());
        assertFalse(guest.canUsePoints());
        assertThrows(PointException.class, () -> guest.usePoints(100));
        assertEquals(0, guest.earnPoints(50_000));
        assertEquals(0, guest.getPoints());
        assertTrue(guest.getUsableCoupons().isEmpty());
        assertFalse(guest.ownsCoupon(new Coupon(new NoDiscount())));
    }

    @Test
    @DisplayName("누적 금액으로 등급을 정할 때 비회원 등급(NONE)은 나오지 않는다")
    void gradeOfNeverReturnsNone() {
        assertEquals(MembershipGrade.BRONZE, MembershipGrade.of(0));
        assertEquals(MembershipGrade.GOLD, MembershipGrade.of(1_000_000));
    }
}
