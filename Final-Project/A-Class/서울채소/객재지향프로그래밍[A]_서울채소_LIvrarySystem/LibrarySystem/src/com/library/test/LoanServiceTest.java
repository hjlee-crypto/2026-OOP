// 경로: src/com/library/test/LoanServiceTest.java
package com.library.test;

import com.library.domain.Book;
import com.library.domain.BookStatus;
import com.library.domain.Category;
import com.library.domain.Loan;
import com.library.domain.Member;
import com.library.domain.MemberGrade;
import com.library.exception.BookAlreadyBorrowedException;
import com.library.exception.BookInUseException;
import com.library.exception.InvalidReturnException;
import com.library.exception.LoanLimitExceededException;
import com.library.exception.MemberNotFoundException;
import com.library.exception.OverdueMemberException;
import com.library.policy.LateFeePolicyFactory;
import com.library.repository.BookRepository;
import com.library.repository.LoanRepository;
import com.library.repository.MemberRepository;
import com.library.service.BookService;
import com.library.service.LoanService;
import com.library.service.MemberService;
import com.library.service.ReturnResult;
import com.library.test.TestRunner.TestCase;

import java.time.LocalDate;
import java.util.List;

import static com.library.test.Assert.assertEquals;
import static com.library.test.Assert.assertFalse;
import static com.library.test.Assert.assertThrows;
import static com.library.test.Assert.assertTrue;

/**
 * LoanService 테스트 - 테스트마다 새 저장소 사용
 */
public class LoanServiceTest {

    private static final LocalDate BASE = LocalDate.of(2026, 3, 1);

    /** 테스트용 독립 환경 */
    private record Env(BookService bookService, MemberService memberService, LoanService loanService,
                       Member regular, Member premium) {
    }

    /** 매번 새 Repository + 도서 6권 + 회원 2명 */
    private static Env newEnv() {
        var bookRepo = new BookRepository();
        var memberRepo = new MemberRepository();
        var loanRepo = new LoanRepository();
        var bookService = new BookService(bookRepo);
        var memberService = new MemberService(memberRepo, loanRepo);
        var loanService = new LoanService(bookRepo, memberRepo, loanRepo, new LateFeePolicyFactory());
        for (int i = 1; i <= 6; i++) {
            bookService.register("도서" + i, "저자" + i, "ISBN-" + i, Category.ETC);
        }
        Member regular = memberService.register("일반회원", "010-1111-1111", MemberGrade.REGULAR);
        Member premium = memberService.register("프리미엄회원", "010-2222-2222", MemberGrade.PREMIUM);
        return new Env(bookService, memberService, loanService, regular, premium);
    }

    public static List<TestCase> tests() {
        return List.of(
                new TestCase("정상 대출 - 상태·반납예정일·대출 수 반영", LoanServiceTest::borrowNormally),
                new TestCase("정상 반납 - 상태 복원·연체 없음", LoanServiceTest::returnNormally),
                new TestCase("한도 정확히 도달 후 1권 더 대출 시 LoanLimitExceededException", LoanServiceTest::loanLimit),
                new TestCase("이미 대출된 도서 대출 시 BookAlreadyBorrowedException", LoanServiceTest::alreadyBorrowed),
                new TestCase("연체 중 회원 대출 시 OverdueMemberException", LoanServiceTest::overdueMember),
                new TestCase("대출 기록 없는 도서 반납 시 InvalidReturnException", LoanServiceTest::returnWithoutLoan),
                new TestCase("없는 회원 대출 시 MemberNotFoundException", LoanServiceTest::memberNotFound),
                new TestCase("같은 도서 두 번 반납 시 InvalidReturnException", LoanServiceTest::returnTwice),
                new TestCase("대출 중 회원 삭제 시 BookInUseException", LoanServiceTest::deleteMemberWithLoan)
        );
    }

    static void borrowNormally() {
        Env env = newEnv();
        Loan loan = env.loanService().borrow(1L, env.regular().getId(), BASE);
        assertEquals(BookStatus.BORROWED, env.bookService().findById(1L).getStatus());
        assertEquals(BASE.plusDays(14), loan.getDueDate());
        assertEquals(1, env.regular().getCurrentLoanCount());

        Loan premiumLoan = env.loanService().borrow(2L, env.premium().getId(), BASE);
        assertEquals(BASE.plusDays(30), premiumLoan.getDueDate());
    }

    static void returnNormally() {
        Env env = newEnv();
        env.loanService().borrow(1L, env.regular().getId(), BASE);
        ReturnResult result = env.loanService().returnBook(1L, BASE.plusDays(5));
        assertTrue(result.loan().isReturned());
        assertEquals(0L, result.overdueDays());
        assertEquals(0L, result.lateFee());
        Book book = env.bookService().findById(1L);
        assertTrue(book.isAvailable());
        assertEquals(0, env.regular().getCurrentLoanCount());
    }

    static void loanLimit() {
        Env env = newEnv();
        long memberId = env.regular().getId();
        env.loanService().borrow(1L, memberId, BASE);
        env.loanService().borrow(2L, memberId, BASE);
        env.loanService().borrow(3L, memberId, BASE); // 정확히 3권 도달
        assertEquals(3, env.regular().getCurrentLoanCount());
        assertFalse(env.regular().canBorrow());
        assertThrows(LoanLimitExceededException.class,
                () -> env.loanService().borrow(4L, memberId, BASE));
        // 실패한 대출은 상태를 바꾸지 않아야 함
        assertTrue(env.bookService().findById(4L).isAvailable());
        assertEquals(3, env.regular().getCurrentLoanCount());
    }

    static void alreadyBorrowed() {
        Env env = newEnv();
        env.loanService().borrow(1L, env.regular().getId(), BASE);
        assertThrows(BookAlreadyBorrowedException.class,
                () -> env.loanService().borrow(1L, env.premium().getId(), BASE));
    }

    static void overdueMember() {
        Env env = newEnv();
        long memberId = env.regular().getId();
        env.loanService().borrow(1L, memberId, BASE);               // 반납예정 BASE+14
        LocalDate later = BASE.plusDays(15);                        // 1일 연체 상태
        assertThrows(OverdueMemberException.class,
                () -> env.loanService().borrow(2L, memberId, later));
        // 반납예정일 당일은 연체 아님 → 대출 가능
        env.loanService().borrow(3L, memberId, BASE.plusDays(14));
        assertEquals(2, env.regular().getCurrentLoanCount());
    }

    static void returnWithoutLoan() {
        Env env = newEnv();
        assertThrows(InvalidReturnException.class, () -> env.loanService().returnBook(1L, BASE));
    }

    static void memberNotFound() {
        Env env = newEnv();
        MemberNotFoundException e = assertThrows(MemberNotFoundException.class,
                () -> env.loanService().borrow(1L, 999L, BASE));
        assertTrue(e.getMessage().contains("999"), "메시지에 회원 ID가 포함되어야 합니다.");
        assertTrue(env.bookService().findById(1L).isAvailable());
    }

    static void returnTwice() {
        Env env = newEnv();
        env.loanService().borrow(1L, env.regular().getId(), BASE);
        env.loanService().returnBook(1L, BASE.plusDays(1));
        assertThrows(InvalidReturnException.class,
                () -> env.loanService().returnBook(1L, BASE.plusDays(2)));
        assertEquals(0, env.regular().getCurrentLoanCount());
    }

    static void deleteMemberWithLoan() {
        Env env = newEnv();
        env.loanService().borrow(1L, env.regular().getId(), BASE);
        assertThrows(BookInUseException.class, () -> env.memberService().delete(env.regular().getId()));
        env.loanService().returnBook(1L, BASE.plusDays(1));
        env.memberService().delete(env.regular().getId());
        assertThrows(MemberNotFoundException.class, () -> env.memberService().findById(env.regular().getId()));
    }
}
