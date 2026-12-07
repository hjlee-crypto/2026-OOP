package com.library.model;

import java.time.LocalDate;
import java.util.Objects;

/** returnDate == null이면 대출 중. Book에는 대출 상태를 중복 저장하지 않는다. */
public final class Loan {
    private final String loanId;
    private final String bookId;
    private final String memberId;
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private final LocalDate returnDate;

    public Loan(String loanId, String bookId, String memberId,
                LocalDate loanDate, LocalDate dueDate) {
        this(loanId, bookId, memberId, loanDate, dueDate, null);
    }

    public Loan(String loanId, String bookId, String memberId,
                LocalDate loanDate, LocalDate dueDate, LocalDate returnDate) {
        this.loanId = Validation.requiredText(loanId, "loanId");
        this.bookId = Validation.requiredText(bookId, "bookId");
        this.memberId = Validation.requiredText(memberId, "memberId");
        this.loanDate = Objects.requireNonNull(loanDate, "loanDate");
        this.dueDate = Objects.requireNonNull(dueDate, "dueDate");
        if (dueDate.isBefore(loanDate)) {
            throw new IllegalArgumentException("dueDate must not precede loanDate");
        }
        if (returnDate != null) validateReturnDate(returnDate);
        this.returnDate = returnDate;
    }

    public String getLoanId() { return loanId; }
    public String getBookId() { return bookId; }
    public String getMemberId() { return memberId; }
    public LocalDate getLoanDate() { return loanDate; }
    public LocalDate getDueDate() { return dueDate; }
    /** 미반납이면 null. */
    public LocalDate getReturnDate() { return returnDate; }
    public boolean isReturned() { return returnDate != null; }

    /** 반납 시 필수인 날짜를 검사한다. 대출일 당일과 예정일 이후 반납도 유효하다. */
    private void validateReturnDate(LocalDate returnDate) {
        Objects.requireNonNull(returnDate, "returnDate");
        if (returnDate.isBefore(loanDate)) {
            throw new IllegalArgumentException("returnDate must not precede loanDate");
        }
    }

    /**
     * 원본을 변경하지 않고 같은 식별자/대출 정보의 반납 완료 객체를 반환한다.
     * 잘못된 날짜는 검증 예외, 이미 반납된 객체에 대한 재반납은 IllegalStateException이다.
     * 저장은 수행하지 않으며 LoanService에서 반환 객체를 저장한다.
     */
    public Loan returnOn(LocalDate returnDate) {
        validateReturnDate(returnDate);
        if (isReturned()) {
            throw new IllegalStateException("loan is already returned");
        }
        return new Loan(loanId, bookId, memberId, loanDate, dueDate, returnDate);
    }

    /**
     * 현재 미반납인 대출의 기준일 현재 연체 여부. 예정일 당일은 연체가 아니다.
     * 반납 완료 건은 false이며, 과거의 지연 반납 이력을 판단하는 메서드는 아니다.
     */
    public boolean isOverdue(LocalDate referenceDate) {
        Objects.requireNonNull(referenceDate, "referenceDate");
        return !isReturned() && referenceDate.isAfter(dueDate);
    }
}
