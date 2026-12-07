package cinema.pricing;

import cinema.model.CustomerType;
import cinema.model.Showtime;

/**
 * 21시 이후 시작하는 상영 1,000원 정액 할인.
 * DiscountPolicy 를 구현해 목록에 등록만 하면 되며 PriceCalculator 는 수정하지 않는다 (OCP 확장 사례).
 */
public class NightDiscount implements DiscountPolicy {
    private static final int NIGHT_HOUR = 21;
    private static final int AMOUNT = 1000;

    @Override
    public String getName() {
        return "심야 -" + AMOUNT + "원";
    }

    @Override
    public boolean isApplicable(Showtime showtime, CustomerType type) {
        return showtime.getStartTime().getHour() >= NIGHT_HOUR;
    }

    @Override
    public int apply(int price) {
        return Math.max(0, price - AMOUNT);
    }
}
