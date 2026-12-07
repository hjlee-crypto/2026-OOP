// 경로: src/com/library/domain/Member.java
package com.library.domain;

import java.util.Objects;

/**
 * 회원 추상 클래스 - 등급별 규칙은 하위 클래스가 결정
 */
// [OOP-추상화] 등급별로 달라지는 규칙을 추상 메서드로 분리
// [SOLID-OCP] 새 등급은 하위 클래스 추가로 확장, 기존 코드 수정 불필요
public abstract class Member {

    // [OOP-캡슐화] 필드 private, 대출 수는 증감 메서드로만 변경
    private final Long id;
    private final String name;
    private final String phone;
    private int currentLoanCount;

    protected Member(Long id, String name, String phone) {
        this.id = Objects.requireNonNull(id, "회원 ID는 필수입니다.");
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("이름은 비어 있을 수 없습니다.");
        }
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("전화번호는 비어 있을 수 없습니다.");
        }
        this.name = name.trim();
        this.phone = phone.trim();
        this.currentLoanCount = 0;
    }

    /** 최대 대출 가능 권수 */
    public abstract int getMaxLoanCount();

    /** 대출 기간(일) */
    public abstract int getLoanPeriodDays();

    /** 회원 등급 */
    public abstract MemberGrade getGrade();

    /** 추가 대출 가능 여부 */
    public boolean canBorrow() {
        return currentLoanCount < getMaxLoanCount();
    }

    /** 대출 수 +1 */
    public void increaseLoanCount() {
        if (!canBorrow()) {
            throw new IllegalStateException("대출 한도를 초과했습니다. (회원 ID: " + id + ")");
        }
        currentLoanCount++;
    }

    /** 대출 수 -1 */
    public void decreaseLoanCount() {
        if (currentLoanCount <= 0) {
            throw new IllegalStateException("감소시킬 대출 수가 없습니다. (회원 ID: " + id + ")");
        }
        currentLoanCount--;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public int getCurrentLoanCount() {
        return currentLoanCount;
    }

    @Override
    public String toString() {
        return "[%d] %s (%s) | %s | 대출 %d/%d권 | 기간 %d일"
                .formatted(id, name, getGrade().getLabel(), phone,
                        currentLoanCount, getMaxLoanCount(), getLoanPeriodDays());
    }
}
