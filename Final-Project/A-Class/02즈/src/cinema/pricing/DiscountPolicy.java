package cinema.pricing;

import cinema.model.CustomerType;
import cinema.model.Showtime;

/**
 * 할인 정책 규약(인터페이스).
 * 새 할인(예: 통신사 할인)은 이 인터페이스를 구현해 목록에 추가하면 되고,
 * PriceCalculator는 수정할 필요가 없다 (OCP).
 */
public interface DiscountPolicy {
    String getName();

    boolean isApplicable(Showtime showtime, CustomerType customerType);

    int apply(int price);
}
