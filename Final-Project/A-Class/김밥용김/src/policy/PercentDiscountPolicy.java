package policy;

import domain.Screening;
import domain.Seat;

import java.util.List;

/** 정률 할인 계산을 담당하는 추상 클래스. 어떤 비율인지, 언제 적용되는지는 하위 클래스가 정한다. */
public abstract class PercentDiscountPolicy extends DiscountPricingPolicy {
    private final int percent;

    protected PercentDiscountPolicy(String name, int percent, PricingPolicy basePolicy) {
        super(name, basePolicy);
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("할인율은 0~100 사이여야 합니다.");
        }
        this.percent = percent;
    }

    @Override
    protected int calculateDiscount(Screening screening, List<Seat> seats, int basePrice) {
        return basePrice * percent / 100;
    }
}
