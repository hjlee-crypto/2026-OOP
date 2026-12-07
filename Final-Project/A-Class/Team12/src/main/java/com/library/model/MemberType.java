package com.library.model;

import java.time.LocalDate;

/**
 * 화면 선택과 표시용 회원 유형.
 * 회원 유형에 따른 객체 생성도 담당한다.
 */
public enum MemberType {

    STUDENT("학생"),
    STAFF("교직원");

    private final String displayName;

    MemberType(String displayName) {
        this.displayName = displayName;
    }

    public Member createMember(
            String memberId,
            String name,
            String phone,
            LocalDate registeredAt
    ) {
        return switch (this) {
            case STUDENT ->
                    new StudentMember(memberId, name, phone, registeredAt);

            case STAFF ->
                    new StaffMember(memberId, name, phone, registeredAt);
        };
    }

    @Override
    public String toString() {
        return displayName;
    }
}