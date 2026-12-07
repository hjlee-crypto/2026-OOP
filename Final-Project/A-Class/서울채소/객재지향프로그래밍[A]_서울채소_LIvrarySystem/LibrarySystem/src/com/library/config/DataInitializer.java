// 경로: src/com/library/config/DataInitializer.java
package com.library.config;

import com.library.domain.Book;
import com.library.domain.Category;
import com.library.domain.Member;
import com.library.domain.MemberGrade;
import com.library.service.BookService;
import com.library.service.LoanService;
import com.library.service.MemberService;

import java.time.LocalDate;

/**
 * 시연용 초기 데이터 생성
 */
// [SOLID-SRP] 초기 데이터 구성만 담당 (서비스를 통해 생성하므로 규칙 일관성 유지)
public class DataInitializer {

    private final BookService bookService;
    private final MemberService memberService;
    private final LoanService loanService;

    public DataInitializer(BookService bookService, MemberService memberService, LoanService loanService) {
        this.bookService = bookService;
        this.memberService = memberService;
        this.loanService = loanService;
    }

    /** 도서 8권, 회원 3명, 대출 2건(연체 1, 정상 1) 생성 */
    public void initialize() {
        LocalDate today = LocalDate.now();

        // 도서 8권 (카테고리 골고루)
        Book b1 = bookService.register("채식주의자", "한강", "978-89-364-3734-3", Category.NOVEL);
        bookService.register("소년이 온다", "한강", "978-89-364-3413-7", Category.NOVEL);
        bookService.register("코스모스", "Carl Sagan", "978-89-8371-154-7", Category.SCIENCE);
        bookService.register("이기적 유전자", "Richard Dawkins", "978-89-323-7381-2", Category.SCIENCE);
        Book b5 = bookService.register("총, 균, 쇠", "Jared Diamond", "978-89-7041-563-0", Category.HISTORY);
        bookService.register("Clean Code", "Robert C. Martin", "978-0-13-235088-4", Category.IT);
        bookService.register("Effective Java", "Joshua Bloch", "978-0-13-468599-1", Category.IT);
        bookService.register("미움받을 용기", "기시미 이치로", "978-89-969913-9-5", Category.ETC);

        // 회원 3명 (일반 2, 프리미엄 1)
        Member m1 = memberService.register("김철수", "010-1111-2222", MemberGrade.REGULAR);
        memberService.register("이영희", "010-3333-4444", MemberGrade.REGULAR);
        Member m3 = memberService.register("박민수", "010-5555-6666", MemberGrade.PREMIUM);

        // 20일 전 대출 (일반 14일 → 6일 연체 상태)
        loanService.borrow(b1.getId(), m1.getId(), today.minusDays(20));
        // 3일 전 대출 (정상 대출 상태)
        loanService.borrow(b5.getId(), m3.getId(), today.minusDays(3));
    }
}
