package cinema.pricing;

import cinema.model.CustomerType;
import cinema.model.Seat;
import cinema.model.Showtime;

import java.util.ArrayList;
import java.util.List;

/**
 * 요금 계산기: (상영관 기본요금 + 좌석 추가요금)에 등록된 할인 정책을 순서대로 적용한다.
 * 구체적인 할인 클래스를 모르고 DiscountPolicy 타입으로만 다룬다 (다형성, DIP).
 */
public class PriceCalculator {
    private final List<DiscountPolicy> policies;

    public PriceCalculator(List<DiscountPolicy> policies) {
        this.policies = List.copyOf(policies);
    }

    public PriceResult calculate(Showtime showtime, Seat seat, CustomerType type) {
        int base = showtime.getScreen().getBasePrice() + seat.getSurcharge();
        int price = base;
        List<String> applied = new ArrayList<>();
        for (DiscountPolicy p : policies) {
            if (p.isApplicable(showtime, type)) {
                price = p.apply(price);
                applied.add(p.getName());
            }
        }
        price = price / 100 * 100; // 100원 미만 절사
        return new PriceResult(base, price, applied);
    }
}
