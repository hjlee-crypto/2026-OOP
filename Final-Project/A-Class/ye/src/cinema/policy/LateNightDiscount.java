package cinema.policy;

import java.time.LocalTime;

/** 심야 할인 - 밤 10시 이후 시작 회차 2,000원 할인 */
public class LateNightDiscount implements TimeDiscountPolicy {

    private static final LocalTime START = LocalTime.of(22, 0);
    private static final int DISCOUNT_AMOUNT = 2000;

    @Override
    public String getName() {
        return "심야할인";
    }

    // [검토] 22:00 정각부터 23:59까지 해당. 자정이 지난 0시대 회차는 조조할인(MorningDiscount)으로 처리됨
    @Override
    public boolean isApplicable(LocalTime startTime) {
        return !startTime.isBefore(START);   // 22:00 이상
    }

    @Override
    public int applyDiscount(int price) {
        return Math.max(price - DISCOUNT_AMOUNT, 0);
    }
}
