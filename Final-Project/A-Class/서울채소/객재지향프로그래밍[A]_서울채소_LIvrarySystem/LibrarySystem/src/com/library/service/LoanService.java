// 경로: src/com/library/service/LoanService.java
package com.library.service;

import com.library.domain.Book;
import com.library.domain.Loan;
import com.library.domain.Member;
import com.library.exception.BookAlreadyBorrowedException;
import com.library.exception.BookNotFoundException;
import com.library.exception.InvalidReturnException;
import com.library.exception.LoanLimitExceededException;
import com.library.exception.MemberNotFoundException;
import com.library.exception.OverdueMemberException;
import com.library.policy.LateFeePolicy;
import com.library.policy.LateFeePolicyFactory;
import com.library.repository.LoanQueryRepository;
import com.library.repository.Repository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 대출/반납 서비스
 */
// [SOLID-SRP] 대출·반납 흐름 제어만 담당 (연체료 계산은 정책에 위임)
public class LoanService {

    // [SOLID-DIP] 모든 저장소와 정책 팩토리를 생성자로 주입받음 (인터페이스 타입)
    private final Repository<Book, Long> bookRepository;
    private final Repository<Member, Long> memberRepository;
    private final LoanQueryRepository loanRepository;
    private final LateFeePolicyFactory policyFactory;
    private final AtomicLong sequence;

    public LoanService(Repository<Book, Long> bookRepository,
                       Repository<Member, Long> memberRepository,
                       LoanQueryRepository loanRepository,
                       LateFeePolicyFactory policyFactory) {
        this.bookRepository = Objects.requireNonNull(bookRepository);
        this.memberRepository = Objects.requireNonNull(memberRepository);
        this.loanRepository = Objects.requireNonNull(loanRepository);
        this.policyFactory = Objects.requireNonNull(policyFactory);
        long maxId = loanRepository.findAll().stream().mapToLong(Loan::getId).max().orElse(0);
        this.sequence = new AtomicLong(maxId);
    }

    /** 오늘 날짜로 대출 */
    public Loan borrow(Long bookId, Long memberId) {
        return borrow(bookId, memberId, LocalDate.now());
    }

    /** 지정 날짜로 대출 */
    public Loan borrow(Long bookId, Long memberId, LocalDate loanDate) {
        Objects.requireNonNull(loanDate, "대출일은 필수입니다.");

        // 1. 도서 존재 확인
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        // 2. 대출 가능 상태 확인
        if (!book.isAvailable()) {
            throw new BookAlreadyBorrowedException(book);
        }

        // 3. 회원 존재 확인
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));

        // 4. 회원 대출 한도 확인
        // [OOP-다형성] 등급별 한도는 하위 클래스가 결정
        if (!member.canBorrow()) {
            throw new LoanLimitExceededException(member);
        }

        // 5. 연체 중인 대출이 있는 회원 차단 (대출일 기준)
        long overdueCount = loanRepository.findActiveLoansByMemberId(memberId).stream()
                .filter(loan -> loan.isOverdue(loanDate))
                .count();
        if (overdueCount > 0) {
            throw new OverdueMemberException(member, (int) overdueCount);
        }

        // 6. Loan 생성 (반납예정일 = 대출일 + 등급별 기간)
        Loan loan = new Loan(sequence.incrementAndGet(), book, member, loanDate);

        // 7. 도서 상태 변경, 8. 회원 대출 수 증가
        book.markBorrowed();
        member.increaseLoanCount();

        return loanRepository.save(loan);
    }

    /** 오늘 날짜로 반납 */
    public ReturnResult returnBook(Long bookId) {
        return returnBook(bookId, LocalDate.now());
    }

    /** 지정 날짜로 반납 */
    public ReturnResult returnBook(Long bookId, LocalDate returnDate) {
        Objects.requireNonNull(returnDate, "반납일은 필수입니다.");

        // 1. 미반납 대출 조회 (없으면 예외 - 기록 없음 / 이미 반납 모두 포함)
        Loan loan = loanRepository.findActiveLoanByBookId(bookId)
                .orElseThrow(() -> InvalidReturnException.noActiveLoan(bookId));

        if (returnDate.isBefore(loan.getLoanDate())) {
            throw new InvalidReturnException("반납일(%s)이 대출일(%s)보다 빠를 수 없습니다. (도서 ID: %d)"
                    .formatted(returnDate, loan.getLoanDate(), bookId));
        }

        // 2. 반납일 기록
        loan.markReturned(returnDate);

        // 3. 연체일 계산
        long overdueDays = loan.getOverdueDays(returnDate);

        // 4. 등급별 정책으로 연체료 계산
        // [OOP-다형성] 구체 정책을 모른 채 인터페이스로 호출
        // [SOLID-OCP] 새 등급이 추가돼도 이 코드는 변경 없음
        LateFeePolicy policy = policyFactory.getPolicy(loan.getMember().getGrade());
        long lateFee = policy.calculateFee(overdueDays);

        // 5. 도서 상태 복원, 6. 회원 대출 수 감소
        loan.getBook().markReturned();
        loan.getMember().decreaseLoanCount();

        // 7. 결과 반환
        return new ReturnResult(loan, overdueDays, lateFee);
    }

    /** 회원별 대출 기록 (반납 포함, 최신순) */
    public List<Loan> getLoansByMember(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new MemberNotFoundException(memberId);
        }
        return loanRepository.findAll().stream()
                .filter(loan -> loan.getMember().getId().equals(memberId))
                .sorted(Comparator.comparing(Loan::getLoanDate).reversed())
                .toList();
    }

    /** 회원의 미반납 대출 */
    public List<Loan> getActiveLoansByMember(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new MemberNotFoundException(memberId);
        }
        return loanRepository.findActiveLoansByMemberId(memberId);
    }

    /** 오늘 기준 연체 목록 */
    public List<Loan> getOverdueLoans() {
        return getOverdueLoans(LocalDate.now());
    }

    /** 기준일 연체 목록 */
    public List<Loan> getOverdueLoans(LocalDate today) {
        return loanRepository.findOverdueLoans(today);
    }

    /** 전체 대출 기록 */
    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    /** 미반납 대출의 현재 예상 연체료 (화면 표시용) */
    public long estimateLateFee(Loan loan, LocalDate today) {
        return policyFactory.getPolicy(loan.getMember().getGrade())
                .calculateFee(loan.getOverdueDays(today));
    }
}
