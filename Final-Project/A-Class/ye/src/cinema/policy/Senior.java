package cinema.policy;

/** 경로 - 5,000원 정액 할인 (0원 아래로는 내려가지 않음) */
// [검토] 청소년·대학생은 '비율' 할인, 경로는 '정액' 할인 → 같은 applyDiscount()인데 계산 방식이 다름 (다형성)
public class Senior implements AudienceType {

    private static final long serialVersionUID = 1L;

    private static final int DISCOUNT_AMOUNT = 5000;

    @Override
    public String getName() {
        return "경로";
    }

    @Override
    public String getDescription() {
        return "5,000원 할인";
    }

    // [검토] Math.max(…, 0): 조조할인 등으로 가격이 이미 5,000원보다 낮으면 음수가 되므로 최소 0원으로 막음
    //        예) 심야 커플석 14,000 - 2,000 = 12,000 → 경로 7,000원 (FeatureTest)
    @Override
    public int applyDiscount(int price) {
        return Math.max(price - DISCOUNT_AMOUNT, 0);
    }
}
