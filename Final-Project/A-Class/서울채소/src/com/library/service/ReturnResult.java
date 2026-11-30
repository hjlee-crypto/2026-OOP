// 경로: src/com/library/service/ReturnResult.java
package com.library.service;

import com.library.domain.Loan;

/**
 * 반납 처리 결과 (불변 레코드)
 */
// [OOP-캡슐화] record로 결과 값을 불변으로 묶어서 전달
public record ReturnResult(Loan loan, long overdueDays, long lateFee) {

    /** 연체 여부 */
    public boolean isOverdue() {
        return overdueDays > 0;
    }
}
