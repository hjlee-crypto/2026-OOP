// 경로: src/com/library/exception/LoanLimitExceededException.java
package com.library.exception;

import com.library.domain.Member;

/**
 * 회원 대출 한도 초과 시 발생
 */
// [OOP-상속]
public class LoanLimitExceededException extends LibraryException {

    public LoanLimitExceededException(Member member) {
        super("대출 한도를 초과했습니다. (회원 ID: %d, %s, %s 등급 최대 %d권)"
                .formatted(member.getId(), member.getName(),
                        member.getGrade().getLabel(), member.getMaxLoanCount()));
    }
}
