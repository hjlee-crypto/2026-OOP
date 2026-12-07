package policy;

import domain.Screening;
import domain.Seat;

import java.util.List;

/**
 * 할인 정책의 공통 흐름을 정하는 추상 클래스 (템플릿 메소드).
 * "정가 계산 -> 할인액 계산 -> 정가에서 차감" 순서는 여기서 고정하고,
 * 할인액을 어떻게 구할지(calculateDiscount)만 하위 클래스가 정한다.
 */
public abstract class DiscountPricingPolicy implements PricingPolicy {
    private final String name;
    private final PricingPolicy basePolicy;

    /** 정가 계산을 맡을 정책을 외부에서 주입받는다 (구체 클래스가 아닌 인터페이스에 의존). */
    protected DiscountPricingPolicy(String name, PricingPolicy basePolicy) {
        if (basePolicy == null) {
            throw new IllegalArgumentException("기본 요금 정책은 null일 수 없습니다.");
        }
        this.name = name;
        this.basePolicy = basePolicy;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public final int calculateTotalPrice(Screening screening, List<Seat> seats) {
        int base = basePolicy.calculateTotalPrice(screening, seats);
        int discount = Math.max(0, Math.min(calculateDiscount(screening, seats, base), base));
        return base - discount;
    }

    /** 할인액(원). 적용 조건에 맞지 않으면 0을 돌려준다. */
    protected abstract int calculateDiscount(Screening screening, List<Seat> seats, int basePrice);
}
