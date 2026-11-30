// 경로: src/com/library/domain/MemberGrade.java
package com.library.domain;

import java.util.Objects;

/**
 * 회원 등급 - 등급별 회원 객체 생성 방법도 함께 보유
 * (12주차 개선: 생성 책임을 MemberService의 switch에서 이 enum으로 이동)
 */
// [SOLID-OCP] 새 등급은 상수 한 줄 추가로 확장, MemberService는 수정하지 않음
public enum MemberGrade {
    REGULAR("일반", RegularMember::new),
    PREMIUM("프리미엄", PremiumMember::new);

    /** 회원 생성 함수 (id, 이름, 전화번호 → Member) */
    // [SOLID-ISP] 생성에 필요한 메서드 하나만 가진 함수형 인터페이스
    @FunctionalInterface
    public interface MemberCreator {
        Member create(Long id, String name, String phone);
    }

    private final String label;
    // [OOP-캡슐화] 생성 방법은 외부에 노출하지 않고 create()로만 사용
    private final MemberCreator creator;

    MemberGrade(String label, MemberCreator creator) {
        this.label = label;
        this.creator = creator;
    }

    public String getLabel() {
        return label;
    }

    /** 이 등급의 회원 객체 생성 */
    // [OOP-다형성] 반환 타입은 Member, 실제 객체는 등급별 하위 클래스
    public Member create(Long id, String name, String phone) {
        Member member = creator.create(id, name, phone);
        // 상수와 실제 생성 클래스가 어긋나는 실수를 즉시 발견
        if (member.getGrade() != this) {
            throw new IllegalStateException(
                    "등급 설정 오류: %s 상수가 %s 회원을 생성했습니다.".formatted(this, member.getGrade()));
        }
        return Objects.requireNonNull(member);
    }
}
