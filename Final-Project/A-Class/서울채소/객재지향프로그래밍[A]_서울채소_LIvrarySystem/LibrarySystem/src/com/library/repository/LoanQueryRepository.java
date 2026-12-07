// 경로: src/com/library/repository/LoanQueryRepository.java
package com.library.repository;

import com.library.domain.Loan;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 대출 전용 조회 메서드를 추가한 저장소 인터페이스
 * - LoanService가 구현 클래스(LoanRepository)가 아닌 인터페이스에 의존하도록 분리
 */
// [SOLID-DIP] 서비스는 이 인터페이스 타입으로 대출 저장소를 주입받음
// [SOLID-ISP] 대출 조회 기능만 별도 인터페이스로 분리
public interface LoanQueryRepository extends Repository<Loan, Long> {

    /** 도서의 미반납 대출 조회 */
    Optional<Loan> findActiveLoanByBookId(Long bookId);

    /** 회원의 미반납 대출 목록 */
    List<Loan> findActiveLoansByMemberId(Long memberId);

    /** 기준일 현재 연체 중인 대출 목록 */
    List<Loan> findOverdueLoans(LocalDate today);
}
