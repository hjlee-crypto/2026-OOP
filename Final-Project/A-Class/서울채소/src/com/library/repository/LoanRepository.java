// 경로: src/com/library/repository/LoanRepository.java
package com.library.repository;

import com.library.domain.Loan;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 대출 저장소 - 대출 전용 조회 메서드 제공
 */
// [OOP-상속] 제네릭 메모리 저장소를 상속
// [OOP-다형성] LoanQueryRepository 인터페이스 구현
public class LoanRepository extends InMemoryRepository<Loan, Long> implements LoanQueryRepository {

    public LoanRepository() {
        super(Loan::getId);
    }

    @Override
    public Optional<Loan> findActiveLoanByBookId(Long bookId) {
        return findAll().stream()
                .filter(loan -> !loan.isReturned())
                .filter(loan -> loan.getBook().getId().equals(bookId))
                .findFirst();
    }

    @Override
    public List<Loan> findActiveLoansByMemberId(Long memberId) {
        return findAll().stream()
                .filter(loan -> !loan.isReturned())
                .filter(loan -> loan.getMember().getId().equals(memberId))
                .toList();
    }

    @Override
    public List<Loan> findOverdueLoans(LocalDate today) {
        return findAll().stream()
                .filter(loan -> loan.isOverdue(today))
                .toList();
    }
}
