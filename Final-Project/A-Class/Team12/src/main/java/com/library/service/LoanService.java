package com.library.service;

import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.repository.Repository;
import com.library.repository.LoanQueries;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * 대출·반납 업무를 조합한다. 회원 정책과 반납 규칙은 도메인 객체에 위임하고,
 * bookId별 미반납 Loan 하나와 회원별 대출 한도를 저장 전에 검증한다.
 */
public final class LoanService {
    private final Repository<Book, String> books;
    private final Repository<Member, String> members;
    private final Repository<Loan, String> loans;
    private final LoanQueries loanQueries;
    private final Clock clock;

    public LoanService(Repository<Book, String> books, Repository<Member, String> members,
                       Repository<Loan, String> loans) {
        this(books, members, loans, Clock.systemDefaultZone());
    }

    public LoanService(Repository<Book, String> books, Repository<Member, String> members,
                       Repository<Loan, String> loans, Clock clock) {
        this.books = Objects.requireNonNull(books, "books");
        this.members = Objects.requireNonNull(members, "members");
        this.loans = Objects.requireNonNull(loans, "loans");
        this.loanQueries = new LoanQueries(loans);
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public List<Loan> getAllLoans() { return loans.findAll(); }
    public Optional<Loan> findById(String loanId) { return loans.findById(loanId); }
    public LocalDate getToday() { return LocalDate.now(clock); }

    /**
     * 도서·회원 존재, 미반납 중복과 회원 한도를 검증한 뒤 새 대출을 저장한다.
     * 한도와 기간은 Member의 다형적 정책을 사용한다. 검증 실패 시 저장하지 않는다.
     */
    public Loan borrowBook(String bookId, String memberId, LocalDate loanDate) {
        String validBookId = requireId(bookId, "도서 ID");
        String validMemberId = requireId(memberId, "회원 ID");
        Objects.requireNonNull(loanDate, "loanDate");

        if (books.findById(validBookId).isEmpty()) {
            throw new IllegalArgumentException("존재하지 않는 도서입니다: " + validBookId);
        }
        Member member = members.findById(validMemberId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다: " + validMemberId));
        if (loanQueries.hasActiveLoanForBook(validBookId)) {
            throw new IllegalStateException("이미 대출 중인 도서입니다: " + validBookId);
        }
        if (!member.canBorrow(loanQueries.countActiveLoansForMember(validMemberId))) {
            throw new IllegalStateException("회원의 대출 한도에 도달했습니다: " + member.getMaxLoans() + "권");
        }

        LocalDate dueDate;
        try {
            dueDate = loanDate.plusDays(member.getLoanDays());
        } catch (DateTimeException e) {
            throw new IllegalArgumentException("반납 예정일을 계산할 수 없는 대출일입니다.", e);
        }
        Loan loan = new Loan(UUID.randomUUID().toString(), validBookId, validMemberId,
                loanDate, dueDate);
        loans.save(loan);
        return loan;
    }

    /** 최신 대출에 반납 규칙을 적용하고 같은 ID의 새 반납 객체로 교체한다. */
    public Loan returnBook(String loanId, LocalDate returnDate) {
        String validLoanId = requireId(loanId, "대출 ID");
        Loan original = loans.findById(validLoanId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 대출입니다: " + validLoanId));
        Loan returned = original.returnOn(returnDate);
        loans.save(returned);
        return returned;
    }

    private static String requireId(String id, String fieldName) {
        Objects.requireNonNull(id, fieldName);
        if (id.isBlank()) throw new IllegalArgumentException(fieldName + "를 입력하세요.");
        return id.strip();
    }
}
