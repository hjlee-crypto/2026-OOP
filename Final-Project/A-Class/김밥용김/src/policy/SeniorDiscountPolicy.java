package policy;

/** 경로(65세 이상) 30% 할인. */
public class SeniorDiscountPolicy extends PercentDiscountPolicy {
    public SeniorDiscountPolicy() {
        this(new StandardPricingPolicy());
    }

    public SeniorDiscountPolicy(PricingPolicy basePolicy) {
        super("경로 할인(30%)", 30, basePolicy);
    }
}
