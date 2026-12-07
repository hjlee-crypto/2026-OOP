// 경로: src/com/library/domain/RegularMember.java
package com.library.domain;

/**
 * 일반 회원 - 최대 3권, 14일
 */
// [OOP-상속] Member의 공통 속성과 행위를 상속
// [SOLID-LSP] Member 자리에 대체해도 동작이 깨지지 않음
public class RegularMember extends Member {

    private static final int MAX_LOAN_COUNT = 3;
    private static final int LOAN_PERIOD_DAYS = 14;

    public RegularMember(Long id, String name, String phone) {
        super(id, name, phone);
    }

    // [OOP-다형성] 등급별 규칙 재정의
    @Override
    public int getMaxLoanCount() {
        return MAX_LOAN_COUNT;
    }

    @Override
    public int getLoanPeriodDays() {
        return LOAN_PERIOD_DAYS;
    }

    @Override
    public MemberGrade getGrade() {
        return MemberGrade.REGULAR;
    }
}
