package cinema.policy;

import cinema.model.Movie;

/** 청소년 - 20% 할인, 19세 관람가 영화는 예매 불가 */
// [검토] 관객 유형 중 유일하게 canWatch()를 오버라이딩한 클래스 → 19세 영화 제한 규칙이 이 클래스 안에만 있음
public class Youth implements AudienceType {

    private static final long serialVersionUID = 1L;

    private static final int DISCOUNT_RATE = 20;   // %

    @Override
    public String getName() {
        return "청소년";
    }

    @Override
    public String getDescription() {
        return "20% 할인 · 19세 영화 불가";
    }

    // [검토] price * 20 / 100을 먼저 곱하고 나눔 → int 계산이라 price * (20 / 100)으로 쓰면 0이 됨
    //        예) 조조 일반석 8,000원 → 8,000 - 1,600 = 6,400원 (FeatureTest 조조 청소년 6,400원)
    @Override
    public int applyDiscount(int price) {
        return price - price * DISCOUNT_RATE / 100;
    }

    // [검토] 관람 등급이 19 미만(전체·12·15세)이면 true, 19세 영화면 false
    //        → ReservationService.validate()가 false를 받으면 예매를 막고 오류 메시지를 보여 줌
    @Override
    public boolean canWatch(Movie movie) {
        return movie.getAgeLimit() < 19;
    }
}
