// 경로: src/com/library/policy/LateFeePolicy.java
package com.library.policy;

/**
 * 연체료 계산 정책 (전략 패턴)
 */
// [OOP-추상화] 연체료 계산 방법을 추상화
// [SOLID-OCP] 새 정책은 구현체 추가로 확장
// [SOLID-ISP] 메서드 하나뿐인 작은 인터페이스 (함수형 인터페이스)
@FunctionalInterface
public interface LateFeePolicy {

    /** 연체일수에 따른 연체료(원) */
    long calculateFee(long overdueDays);
}
