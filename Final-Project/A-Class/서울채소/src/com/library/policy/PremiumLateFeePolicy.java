// 경로: src/com/library/policy/PremiumLateFeePolicy.java
package com.library.policy;

/**
 * 프리미엄 회원 연체료 정책 - 하루 50원, 상한 2,000원
 */
// [OOP-다형성] LateFeePolicy 구현체
// [SOLID-SRP] 프리미엄 회원 연체료 계산만 담당
public class PremiumLateFeePolicy implements LateFeePolicy {

    public static final long FEE_PER_DAY = 50;
    public static final long MAX_FEE = 2_000;

    @Override
    public long calculateFee(long overdueDays) {
        if (overdueDays <= 0) {
            return 0;
        }
        return Math.min(overdueDays * FEE_PER_DAY, MAX_FEE);
    }
}
