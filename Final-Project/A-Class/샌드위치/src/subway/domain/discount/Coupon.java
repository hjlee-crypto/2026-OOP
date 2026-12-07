package subway.domain.discount;

import subway.exception.CouponException;

import java.io.Serializable;

/**
 * 고객이 가진 쿠폰 한 장.
 * 할인 계산은 DiscountPolicy에 맡기고, 쿠폰은 "사용했는가"만 관리한다 (책임 분리).
 * 사용 여부는 use()/restore()로만 바뀐다 (은닉성).
 */
public class Coupon implements Serializable {

    private final DiscountPolicy policy;
    private boolean used;

    public Coupon(DiscountPolicy policy) {
        this.policy = policy;
    }

    public String getName() {
        return policy.getName();
    }

    public DiscountPolicy getPolicy() {
        return policy;
    }

    public boolean isUsed() {
        return used;
    }

    /** 사용하지 않았고 주문 금액 조건도 맞는가 */
    public boolean isApplicable(int orderAmount) {
        return !used && policy.isApplicable(orderAmount);
    }

    public void use() {
        if (used) {
            throw new CouponException("이미 사용한 쿠폰입니다: " + getName());
        }
        used = true;
    }

    /** 주문 취소·결제 실패 시 쿠폰을 되돌린다 */
    public void restore() {
        used = false;
    }
}
