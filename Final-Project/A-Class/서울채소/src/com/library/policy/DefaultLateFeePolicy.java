// 경로: src/com/library/policy/DefaultLateFeePolicy.java
package com.library.policy;

/**
 * 기본(일반 회원) 연체료 정책 - 하루 100원
 */
// [OOP-다형성] LateFeePolicy 구현체
// [SOLID-SRP] 일반 회원 연체료 계산만 담당
public class DefaultLateFeePolicy implements LateFeePolicy {

    public static final long FEE_PER_DAY = 100;

    @Override
    public long calculateFee(long overdueDays) {
        if (overdueDays <= 0) {
            return 0;
        }
        return overdueDays * FEE_PER_DAY;
    }
}
