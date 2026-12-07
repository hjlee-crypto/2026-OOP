package com.library.model;

import java.time.LocalDate;
import java.util.Objects;

/** 회원 공통 정보와 대출 정책의 추상화. 공통 상태는 불변이며 등록일은 LocalDate로 표현한다. */
public abstract class Member {
    private final String memberId;
    private final String name;
    private final String phone;
    private final LocalDate registeredAt;

    protected Member(String memberId, String name, String phone, LocalDate registeredAt) {
        this.memberId = Validation.requiredText(memberId, "memberId");
        this.name = Validation.requiredText(name, "name");
        this.phone = Validation.requiredText(phone, "phone");
        this.registeredAt = Objects.requireNonNull(registeredAt, "registeredAt");
    }

    public final String getMemberId() { return memberId; }
    public final String getName() { return name; }
    public final String getPhone() { return phone; }
    public final LocalDate getRegisteredAt() { return registeredAt; }

    public abstract int getMaxLoans();
    public abstract int getLoanDays();
    public abstract MemberType getMemberType();

    /** ID·등록일·구체 회원 유형을 보존하고 검증된 새 이름/연락처의 객체를 반환한다. 저장은 하지 않는다. */
    public abstract Member withUpdatedInfo(String name, String phone);

    /** currentLoans는 반납 완료 건을 제외한 현재 대출 권수다. 음수는 잘못된 인수다. */
    public final boolean canBorrow(int currentLoans) {
        if (currentLoans < 0) {
            throw new IllegalArgumentException("currentLoans must not be negative");
        }
        return currentLoans < getMaxLoans();
    }
}
