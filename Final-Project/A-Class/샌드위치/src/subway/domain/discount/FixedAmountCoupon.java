package subway.domain.discount;

/** 최소 주문 금액 이상일 때 정액 할인 */
public class FixedAmountCoupon implements DiscountPolicy {

    private final String name;
    private final int discountAmount;
    private final int minOrderAmount;

    public FixedAmountCoupon(String name, int discountAmount, int minOrderAmount) {
        this.name = name;
        this.discountAmount = discountAmount;
        this.minOrderAmount = minOrderAmount;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean isApplicable(int orderAmount) {
        return orderAmount >= minOrderAmount;
    }

    @Override
    public int calculateDiscount(int orderAmount) {
        if (!isApplicable(orderAmount)) {
            return 0;
        }
        return Math.min(discountAmount, orderAmount);
    }
}
