package com.library.model;

import java.time.LocalDate;

/** 교직원 회원: 최대 10권, 대출 기간 30일. 공통 정보는 부모 클래스에서 관리한다. */
public final class StaffMember extends Member {
    public StaffMember(String memberId, String name, String phone, LocalDate registeredAt) {
        super(memberId, name, phone, registeredAt);
    }

    @Override
    public int getMaxLoans() { return 10; }

    @Override
    public int getLoanDays() { return 30; }

    @Override
    public MemberType getMemberType() { return MemberType.STAFF; }

    @Override
    public StaffMember withUpdatedInfo(String name, String phone) {
        return new StaffMember(getMemberId(), name, phone, getRegisteredAt());
    }
}
