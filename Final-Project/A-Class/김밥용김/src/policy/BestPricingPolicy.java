package policy;

import domain.Screening;
import domain.Seat;

import java.util.ArrayList;
import java.util.List;

/**
 * 여러 요금 정책 중 결제 금액이 가장 낮은 정책을 고른다.
 * 후보를 PricingPolicy 타입으로만 다루므로 새 정책이 늘어나도 이 클래스는 바뀌지 않는다 (다형성, OCP).
 */
public class BestPricingPolicy implements PricingPolicy {
    private final List<PricingPolicy> candidates;

    public BestPricingPolicy(List<PricingPolicy> candidates) {
        if (candidates == null || candidates.isEmpty()) {
            throw new IllegalArgumentException("요금 정책 후보가 비어 있습니다.");
        }
        this.candidates = new ArrayList<>(candidates);
    }

    @Override
    public PricingPolicy resolve(Screening screening, List<Seat> seats) {
        PricingPolicy best = null;
        int bestPrice = Integer.MAX_VALUE;
        for (PricingPolicy candidate : candidates) {
            PricingPolicy resolved = candidate.resolve(screening, seats);
            int price = resolved.calculateTotalPrice(screening, seats);
            if (price < bestPrice) {
                best = resolved;
                bestPrice = price;
            }
        }
        return best;
    }

    @Override
    public int calculateTotalPrice(Screening screening, List<Seat> seats) {
        return resolve(screening, seats).calculateTotalPrice(screening, seats);
    }

    @Override
    public String getName() {
        return "최적 할인 자동 선택";
    }
}
