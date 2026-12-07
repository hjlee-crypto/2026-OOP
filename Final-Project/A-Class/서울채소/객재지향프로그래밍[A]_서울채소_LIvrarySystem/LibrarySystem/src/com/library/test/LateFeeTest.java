// 경로: src/com/library/test/LateFeeTest.java
package com.library.test;

import com.library.domain.Category;
import com.library.domain.Member;
import com.library.domain.MemberGrade;
import com.library.policy.DefaultLateFeePolicy;
import com.library.policy.LateFeePolicy;
import com.library.policy.LateFeePolicyFactory;
import com.library.policy.PremiumLateFeePolicy;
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
import static com.library.test.Assert.assertTrue;

/**
 * 연체료 정책 및 연체일 경계값 테스트
 */
public class LateFeeTest {

    private static final LocalDate BASE = LocalDate.of(2026, 3, 1);

    /** 테스트용 독립 환경 */
    private record Env(LoanService loanService, Member regular, Member premium) {
    }

    private static Env newEnv() {
        var bookRepo = new BookRepository();
        var memberRepo = new MemberRepository();
        var loanRepo = new LoanRepository();
        var bookService = new BookService(bookRepo);
        var memberService = new MemberService(memberRepo, loanRepo);
        var loanService = new LoanService(bookRepo, memberRepo, loanRepo, new LateFeePolicyFactory());
        bookService.register("도서1", "저자1", "ISBN-1", Category.ETC);
        bookService.register("도서2", "저자2", "ISBN-2", Category.ETC);
        Member regular = memberService.register("일반", "010-1", MemberGrade.REGULAR);
        Member premium = memberService.register("프리미엄", "010-2", MemberGrade.PREMIUM);
        return new Env(loanService, regular, premium);
    }

    public static List<TestCase> tests() {
        return List.of(
                new TestCase("연체 0일 → 연체료 0원", LateFeeTest::zeroDays),
                new TestCase("연체 1일 → 일반 100원 / 프리미엄 50원", LateFeeTest::oneDay),
                new TestCase("반납예정일 당일 반납은 연체 아님 (경계값)", LateFeeTest::dueDateBoundary),
                new TestCase("반납예정일 다음날 반납은 1일 연체 (경계값)", LateFeeTest::dayAfterDueDate),
                new TestCase("같은 연체일 일반/프리미엄 연체료 차이", LateFeeTest::regularVsPremium),
                new TestCase("프리미엄 연체료 상한 2,000원 적용", LateFeeTest::premiumCap),
                new TestCase("Factory가 등급별 정책 반환", LateFeeTest::factoryReturnsPolicy)
        );
    }

    static void zeroDays() {
        assertEquals(0L, new DefaultLateFeePolicy().calculateFee(0));
        assertEquals(0L, new PremiumLateFeePolicy().calculateFee(0));
    }

    static void oneDay() {
        assertEquals(100L, new DefaultLateFeePolicy().calculateFee(1));
        assertEquals(50L, new PremiumLateFeePolicy().calculateFee(1));
    }

    static void dueDateBoundary() {
        Env env = newEnv();
        var loan = env.loanService().borrow(1L, env.regular().getId(), BASE);
        assertFalse(loan.isOverdue(loan.getDueDate()), "반납예정일 당일은 연체가 아니어야 합니다.");
        ReturnResult result = env.loanService().returnBook(1L, loan.getDueDate());
        assertEquals(0L, result.overdueDays());
        assertEquals(0L, result.lateFee());
    }

    static void dayAfterDueDate() {
        Env env = newEnv();
        var loan = env.loanService().borrow(1L, env.regular().getId(), BASE);
        assertTrue(loan.isOverdue(loan.getDueDate().plusDays(1)));
        ReturnResult result = env.loanService().returnBook(1L, loan.getDueDate().plusDays(1));
        assertEquals(1L, result.overdueDays());
        assertEquals(100L, result.lateFee());
    }

    static void regularVsPremium() {
        Env env = newEnv();
        var regularLoan = env.loanService().borrow(1L, env.regular().getId(), BASE);
        var premiumLoan = env.loanService().borrow(2L, env.premium().getId(), BASE);
        // 둘 다 반납예정일 + 10일에 반납
        ReturnResult r = env.loanService().returnBook(1L, regularLoan.getDueDate().plusDays(10));
        ReturnResult p = env.loanService().returnBook(2L, premiumLoan.getDueDate().plusDays(10));
        assertEquals(10L, r.overdueDays());
        assertEquals(10L, p.overdueDays());
        assertEquals(1_000L, r.lateFee());
        assertEquals(500L, p.lateFee());
    }

    static void premiumCap() {
        LateFeePolicy premium = new PremiumLateFeePolicy();
        assertEquals(2_000L, premium.calculateFee(40));  // 정확히 상한
        assertEquals(2_000L, premium.calculateFee(100)); // 상한 초과 → 2,000원
        assertEquals(1_950L, premium.calculateFee(39));  // 상한 미만

        Env env = newEnv();
        var loan = env.loanService().borrow(2L, env.premium().getId(), BASE);
        ReturnResult result = env.loanService().returnBook(2L, loan.getDueDate().plusDays(60));
        assertEquals(60L, result.overdueDays());
        assertEquals(2_000L, result.lateFee());
    }

    static void factoryReturnsPolicy() {
        var factory = new LateFeePolicyFactory();
        assertTrue(factory.getPolicy(MemberGrade.REGULAR) instanceof DefaultLateFeePolicy);
        assertTrue(factory.getPolicy(MemberGrade.PREMIUM) instanceof PremiumLateFeePolicy);
    }
}
