// 경로: src/com/library/test/MemberServiceTest.java
package com.library.test;

import com.library.domain.Category;
import com.library.domain.Member;
import com.library.domain.MemberGrade;
import com.library.domain.PremiumMember;
import com.library.domain.RegularMember;
import com.library.exception.BookInUseException;
import com.library.exception.MemberNotFoundException;
import com.library.policy.LateFeePolicyFactory;
import com.library.repository.BookRepository;
import com.library.repository.LoanRepository;
import com.library.repository.MemberRepository;
import com.library.service.BookService;
import com.library.service.LoanService;
import com.library.service.MemberService;
import com.library.test.TestRunner.TestCase;

import java.time.LocalDate;
import java.util.List;

import static com.library.test.Assert.assertEquals;
import static com.library.test.Assert.assertThrows;
import static com.library.test.Assert.assertTrue;

/**
 * MemberService 테스트 (12주차 설계 개선 검증) - 테스트마다 새 저장소 사용
 */
public class MemberServiceTest {

    private static final LocalDate BASE = LocalDate.of(2026, 3, 1);

    /** 테스트용 독립 환경 */
    private record Env(MemberService memberService, LoanService loanService) {
    }

    private static Env newEnv() {
        var bookRepo = new BookRepository();
        var memberRepo = new MemberRepository();
        var loanRepo = new LoanRepository();
        var bookService = new BookService(bookRepo);
        bookService.register("도서1", "저자1", "ISBN-1", Category.ETC);
        var memberService = new MemberService(memberRepo, loanRepo);
        var loanService = new LoanService(bookRepo, memberRepo, loanRepo, new LateFeePolicyFactory());
        return new Env(memberService, loanService);
    }

    public static List<TestCase> tests() {
        return List.of(
                new TestCase("등급별로 알맞은 하위 클래스가 생성됨", MemberServiceTest::createsSubclassByGrade),
                new TestCase("모든 등급 상수가 자기 등급의 회원을 생성 (새 등급 추가 시 안전장치)", MemberServiceTest::everyGradeCreatesMatchingMember),
                new TestCase("회원 ID가 1부터 순서대로 부여됨", MemberServiceTest::idsIncrease),
                new TestCase("대출 중 회원 삭제 시 BookInUseException, 반납 후 삭제 가능", MemberServiceTest::deleteChecksActiveLoans)
        );
    }

    static void createsSubclassByGrade() {
        Env env = newEnv();
        Member regular = env.memberService().register("일반", "010-1", MemberGrade.REGULAR);
        Member premium = env.memberService().register("프리미엄", "010-2", MemberGrade.PREMIUM);
        assertTrue(regular instanceof RegularMember, "REGULAR는 RegularMember여야 합니다.");
        assertTrue(premium instanceof PremiumMember, "PREMIUM은 PremiumMember여야 합니다.");
        assertEquals(3, regular.getMaxLoanCount());
        assertEquals(30, premium.getLoanPeriodDays());
    }

    static void everyGradeCreatesMatchingMember() {
        for (MemberGrade grade : MemberGrade.values()) {
            Member member = grade.create(1L, "테스트", "010-0");
            assertEquals(grade, member.getGrade());
        }
    }

    static void idsIncrease() {
        Env env = newEnv();
        assertEquals(1L, env.memberService().register("A", "010-1", MemberGrade.REGULAR).getId());
        assertEquals(2L, env.memberService().register("B", "010-2", MemberGrade.PREMIUM).getId());
    }

    static void deleteChecksActiveLoans() {
        Env env = newEnv();
        Member member = env.memberService().register("대출자", "010-1", MemberGrade.REGULAR);
        env.loanService().borrow(1L, member.getId(), BASE);
        assertThrows(BookInUseException.class, () -> env.memberService().delete(member.getId()));
        env.loanService().returnBook(1L, BASE.plusDays(1));
        env.memberService().delete(member.getId());
        assertThrows(MemberNotFoundException.class, () -> env.memberService().findById(member.getId()));
    }
}
