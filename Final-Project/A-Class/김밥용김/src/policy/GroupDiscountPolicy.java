package policy;

import domain.Screening;
import domain.Seat;

import java.util.List;

/**
 * 4명 이상 단체 예매 10% 할인. 정률 계산은 상속받고 적용 조건만 재정의(오버라이딩)한다.
 * 인원은 좌석 수가 아니라 Seat.getCapacity()의 합으로 센다(커플석은 2명).
 */
public class GroupDiscountPolicy extends PercentDiscountPolicy {
    private static final int MIN_GROUP_SIZE = 4;

    public GroupDiscountPolicy() {
        this(new StandardPricingPolicy());
    }

    public GroupDiscountPolicy(PricingPolicy basePolicy) {
        super("단체 할인(4명 이상 10%)", 10, basePolicy);
    }

    @Override
    protected int calculateDiscount(Screening screening, List<Seat> seats, int basePrice) {
        int headCount = 0;
        for (Seat seat : seats) {
            headCount += seat.getCapacity();
        }
        if (headCount < MIN_GROUP_SIZE) {
            return 0;
        }
        return super.calculateDiscount(screening, seats, basePrice);
    }
}
