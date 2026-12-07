package subway.domain.discount;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import subway.exception.CouponException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CouponTest {

    @Test
    @DisplayName("쿠폰은 한 번만 사용할 수 있고, 복구하면 다시 쓸 수 있다")
    void useOnce() {
        Coupon coupon = new Coupon(new RateCoupon("10%", 10, 2_000));
        coupon.use();
        assertTrue(coupon.isUsed());
        assertThrows(CouponException.class, coupon::use);

        coupon.restore();
        assertFalse(coupon.isUsed());
    }

    @Test
    @DisplayName("정액 쿠폰은 최소 주문 금액 미만이면 적용되지 않는다")
    void fixedAmountMinimum() {
        FixedAmountCoupon policy = new FixedAmountCoupon("3,000원", 3_000, 10_000);
        assertFalse(policy.isApplicable(9_999));
        assertEquals(0, policy.calculateDiscount(9_999));
        assertEquals(3_000, policy.calculateDiscount(10_000));
        assertFalse(new Coupon(policy).isApplicable(9_999));
    }

    @Test
    @DisplayName("정률 쿠폰은 최대 할인 금액을 넘지 않는다")
    void rateCap() {
        RateCoupon policy = new RateCoupon("10%", 10, 2_000);
        assertEquals(1_000, policy.calculateDiscount(10_000));
        assertEquals(2_000, policy.calculateDiscount(50_000));
    }
}
