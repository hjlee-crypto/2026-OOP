package cinema.policy;

import java.time.LocalTime;

/** 조조 할인 - 오전 10시 이전 시작 회차 4,000원 할인 */
// [검토] 기준 시각과 할인 금액을 static final 상수로 둠 → 정책이 바뀌면 이 두 줄만 고치면 됨
public class MorningDiscount implements TimeDiscountPolicy {

    private static final LocalTime END = LocalTime.of(10, 0);
    private static final int DISCOUNT_AMOUNT = 4000;

    @Override
    public String getName() {
        return "조조할인";
    }

    // [검토] isBefore(10:00) → 9:59까지 해당, 10:00 정각은 해당 안 됨
    //        단, 0시~6시 같은 새벽 회차도 "10시 이전"이라 조조로 처리됨 (현재 예시 데이터에는 새벽 회차 없음)
    @Override
    public boolean isApplicable(LocalTime startTime) {
        return startTime.isBefore(END);
    }

    @Override
    public int applyDiscount(int price) {
        return Math.max(price - DISCOUNT_AMOUNT, 0);
    }
}
