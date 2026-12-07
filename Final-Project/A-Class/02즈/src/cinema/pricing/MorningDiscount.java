package cinema.pricing;

import cinema.model.CustomerType;
import cinema.model.Showtime;

/** 10시 이전 상영 2,000원 정액 할인 (정률 할인이 아니므로 인터페이스를 직접 구현). */
public class MorningDiscount implements DiscountPolicy {
    private static final int AMOUNT = 2000;

    @Override
    public String getName() {
        return "조조 -" + AMOUNT + "원";
    }

    @Override
    public boolean isApplicable(Showtime showtime, CustomerType type) {
        return showtime.isMorning();
    }

    @Override
    public int apply(int price) {
        return Math.max(0, price - AMOUNT);
    }
}
