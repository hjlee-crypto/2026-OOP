package com.library.repository;

import com.library.model.Loan;

import java.util.Objects;
import java.util.stream.Stream;

/** BookService와 LoanService가 사용할 공통 읽기 전용 조회. 저장소/상태의 복사본을 보관하지 않는다. */
public final class LoanQueries {
    private final Repository<Loan, String> loans;

    public LoanQueries(Repository<Loan, String> loans) {
        this.loans = Objects.requireNonNull(loans, "loans");
    }

    /** 대출 가능 여부와 중복 대출 검증에서 공통으로 사용할 미반납 여부. */
    public boolean hasActiveLoanForBook(String bookId) {
        return forBook(bookId).anyMatch(loan -> !loan.isReturned());
    }

    /** 반납 여부와 무관한 이력 존재 여부. 도서 삭제의 사전 검사에 사용한다. */
    public boolean hasHistoryForBook(String bookId) {
        return forBook(bookId).findAny().isPresent();
    }

    /** 다른 회원과 반납 완료 건을 제외한 현재 대출 수. 항상 공유 저장소를 조회한다. */
    public int countActiveLoansForMember(String memberId) {
        Objects.requireNonNull(memberId, "memberId");
        if (memberId.isBlank()) throw new IllegalArgumentException("memberId must not be blank");
        return Math.toIntExact(loans.findAll().stream()
                .filter(loan -> loan.getMemberId().equals(memberId) && !loan.isReturned()).count());
    }

    private Stream<Loan> forBook(String bookId) {
        Objects.requireNonNull(bookId, "bookId");
        if (bookId.isBlank()) throw new IllegalArgumentException("bookId must not be blank");
        return loans.findAll().stream().filter(loan -> loan.getBookId().equals(bookId));
    }
}
