// 경로: src/com/library/policy/LateFeePolicyFactory.java
package com.library.policy;

import com.library.domain.MemberGrade;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * 회원 등급별 연체료 정책을 제공하는 팩토리
 * - 새 등급 추가 시 이 팩토리에 정책만 등록하면 되고 Service는 수정하지 않음
 */
// [SOLID-OCP] 등급 추가 시 Service 변경 없이 Factory만 확장
// [SOLID-SRP] 등급 → 정책 매핑만 담당
public class LateFeePolicyFactory {

    // [OOP-캡슐화] 등급별 정책 매핑을 내부에 숨김
    private final Map<MemberGrade, LateFeePolicy> policies = new EnumMap<>(MemberGrade.class);

    /** 기본 정책 등록 */
    public LateFeePolicyFactory() {
        policies.put(MemberGrade.REGULAR, new DefaultLateFeePolicy());
        policies.put(MemberGrade.PREMIUM, new PremiumLateFeePolicy());
    }

    /** 등급별 정책 등록/교체 (확장 지점) */
    public void register(MemberGrade grade, LateFeePolicy policy) {
        policies.put(Objects.requireNonNull(grade), Objects.requireNonNull(policy));
    }

    /** 등급에 맞는 정책 반환 (미등록 등급은 기본 정책) */
    // [OOP-다형성] 호출자는 구체 정책을 모른 채 LateFeePolicy로 사용
    public LateFeePolicy getPolicy(MemberGrade grade) {
        return policies.getOrDefault(grade, new DefaultLateFeePolicy());
    }
}
