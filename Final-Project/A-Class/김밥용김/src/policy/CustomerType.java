package policy;

/** 고객 유형. 유형마다 기본으로 적용되는 요금 정책을 가진다. */
public enum CustomerType {
    ADULT("일반", new StandardPricingPolicy()),
    CHILD("어린이(12세 이하)", new ChildDiscountPolicy()),
    SENIOR("경로(65세 이상)", new SeniorDiscountPolicy());

    private static final int MAX_CHILD_AGE = 12;
    private static final int MIN_SENIOR_AGE = 65;

    private final String label;
    private final PricingPolicy policy;

    CustomerType(String label, PricingPolicy policy) {
        this.label = label;
        this.policy = policy;
    }

    public String getLabel() {
        return label;
    }

    public PricingPolicy getPolicy() {
        return policy;
    }

    /** 나이로 고객 유형을 결정한다. 스스로 유형을 고르는 방식의 부정 사용을 막는다. */
    public static CustomerType fromAge(int age) {
        if (age < 1 || age > 120) {
            throw new IllegalArgumentException("나이는 1~120 사이여야 합니다.");
        }
        if (age <= MAX_CHILD_AGE) {
            return CHILD;
        }
        if (age >= MIN_SENIOR_AGE) {
            return SENIOR;
        }
        return ADULT;
    }
}
