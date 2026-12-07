package subway.domain.discount;

/** 할인 없음. null 대신 사용해 OrderService에서 null 검사를 없앤다. */
public class NoDiscount implements DiscountPolicy {

    @Override
    public String getName() {
        return "할인 없음";
    }

    @Override
    public int calculateDiscount(int orderAmount) {
        return 0;
    }
}
