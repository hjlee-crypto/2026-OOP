package policy;

/** 어린이(12세 이하) 50% 할인. */
public class ChildDiscountPolicy extends PercentDiscountPolicy {
    public ChildDiscountPolicy() {
        this(new StandardPricingPolicy());
    }

    public ChildDiscountPolicy(PricingPolicy basePolicy) {
        super("어린이 할인(50%)", 50, basePolicy);
    }
}
