package cinema.policy;

import java.time.LocalTime;

/** 점심 할인 - 낮 12시~2시 사이에 시작하는 회차 1,000원 할인 */
// [검토] 수연이 추가한 할인. 기존 클래스는 Main의 할인 목록에 한 줄만 추가함 (PriceCalculator 수정 없음)
public class LunchDiscount implements TimeDiscountPolicy {

    private static final LocalTime START = LocalTime.of(12, 0);
    private static final LocalTime END = LocalTime.of(14, 0);
    private static final int DISCOUNT_AMOUNT = 1000;

    @Override
    public String getName() {
        return "점심할인";
    }

    // [검토] "12:00 이상 그리고 14:00 미만" → 12:00 정각은 포함, 14:00 정각은 제외
    //        !isBefore(START)는 "12시보다 이르지 않다" = 12시 이상
    @Override
    public boolean isApplicable(LocalTime startTime) {
        return !startTime.isBefore(START) && startTime.isBefore(END);
    }

    @Override
    public int applyDiscount(int price) {
        return Math.max(price - DISCOUNT_AMOUNT, 0);
    }
}
