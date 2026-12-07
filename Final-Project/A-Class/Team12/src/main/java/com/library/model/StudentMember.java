package com.library.model;

import java.time.LocalDate;

/** 학생 회원: 최대 3권, 대출 기간 14일. 공통 정보는 부모 클래스에서 관리한다. */
public final class StudentMember extends Member {
    public StudentMember(String memberId, String name, String phone, LocalDate registeredAt) {
        super(memberId, name, phone, registeredAt);
    }

    @Override
    public int getMaxLoans() { return 3; }

    @Override
    public int getLoanDays() { return 14; }

    @Override
    public MemberType getMemberType() { return MemberType.STUDENT; }

    @Override
    public StudentMember withUpdatedInfo(String name, String phone) {
        return new StudentMember(getMemberId(), name, phone, getRegisteredAt());
    }
}
