package subway.domain.discount;

/** 정률 할인 (최대 할인 금액 제한) */
public class RateCoupon implements DiscountPolicy {

    private final String name;
    private final int percent;
    private final int maxDiscount;

    public RateCoupon(String name, int percent, int maxDiscount) {
        if (percent <= 0 || percent >= 100) {
            throw new IllegalArgumentException("할인율은 1~99% 사이여야 합니다.");
        }
        this.name = name;
        this.percent = percent;
        this.maxDiscount = maxDiscount;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int calculateDiscount(int orderAmount) {
        return Math.min(orderAmount * percent / 100, maxDiscount);
    }
}
