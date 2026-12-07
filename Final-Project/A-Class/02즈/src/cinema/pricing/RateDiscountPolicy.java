package cinema.pricing;

/** 정률 할인의 공통 로직을 담은 추상 클래스. 적용 조건과 이름만 하위 클래스가 정한다. */
public abstract class RateDiscountPolicy implements DiscountPolicy {
    private final int ratePercent;

    protected RateDiscountPolicy(int ratePercent) {
        if (ratePercent < 0 || ratePercent > 100) {
            throw new IllegalArgumentException("할인율은 0~100 사이여야 합니다.");
        }
        this.ratePercent = ratePercent;
    }

    @Override
    public int apply(int price) {
        return price - price * ratePercent / 100;
    }

    protected int getRatePercent() {
        return ratePercent;
    }
}
