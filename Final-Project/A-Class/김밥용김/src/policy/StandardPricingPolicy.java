package policy;

import domain.Screening;
import domain.Seat;
import java.util.List;

/** 할인 없는 기본 요금 정책. 좌석별 요금 계산은 Screening에 위임한다. */
public class StandardPricingPolicy implements PricingPolicy {
    @Override
    public int calculateTotalPrice(Screening screening, List<Seat> seats) {
        return screening.calculateListPrice(seats);
    }
}
