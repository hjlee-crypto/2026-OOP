package policy;

import domain.Screening;
import domain.Seat;

import java.util.List;

/**
 * 요금 정책 규약 (추상성). Reservation은 이 타입만 알고 구체 정책은 모른다 (다형성).
 */
public interface PricingPolicy {
    int calculateTotalPrice(Screening screening, List<Seat> seats);

    /** 영수증에 표시할 정책 이름. */
    default String getName() {
        return "할인 없음";
    }

    /** 실제로 적용될 정책을 돌려준다. 여러 정책 중 고르는 정책(BestPricingPolicy)이 재정의한다. */
    default PricingPolicy resolve(Screening screening, List<Seat> seats) {
        return this;
    }
}
