package subway.domain.discount;

import java.io.Serializable;

/**
 * 할인 정책 규약.
 * 새 할인(예: 생일 쿠폰)을 추가할 때 OrderService는 수정하지 않고
 * 이 인터페이스를 구현한 클래스만 추가하면 된다 (개방-폐쇄 원칙).
 */
public interface DiscountPolicy extends Serializable {

    String getName();

    /** 이 주문 금액에 적용 가능한가 (최소 주문 금액 조건 등) */
    default boolean isApplicable(int orderAmount) {
        return true;
    }

    /** 할인 금액. 적용 불가하면 0 */
    int calculateDiscount(int orderAmount);
}
