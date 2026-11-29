// 경로: src/com/library/exception/OverdueMemberException.java
package com.library.exception;

import com.library.domain.Member;

/**
 * 연체 중인 대출이 있는 회원이 대출하려 할 때 발생
 */
// [OOP-상속]
public class OverdueMemberException extends LibraryException {

    public OverdueMemberException(Member member, int overdueCount) {
        super("연체 중인 도서가 있어 대출할 수 없습니다. (회원 ID: %d, %s, 연체 %d건)"
                .formatted(member.getId(), member.getName(), overdueCount));
    }
}
