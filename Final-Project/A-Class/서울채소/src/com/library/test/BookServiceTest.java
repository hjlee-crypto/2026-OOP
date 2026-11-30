// 경로: src/com/library/test/BookServiceTest.java
package com.library.test;

import com.library.domain.Book;
import com.library.domain.BookStatus;
import com.library.domain.Category;
import com.library.domain.MemberGrade;
import com.library.exception.BookInUseException;
import com.library.exception.BookNotFoundException;
import com.library.policy.LateFeePolicyFactory;
import com.library.repository.BookRepository;
import com.library.repository.LoanRepository;
import com.library.repository.MemberRepository;
import com.library.service.BookService;
import com.library.service.LoanService;
import com.library.service.MemberService;
import com.library.test.TestRunner.TestCase;

import java.util.List;

import static com.library.test.Assert.assertEquals;
import static com.library.test.Assert.assertFalse;
import static com.library.test.Assert.assertThrows;
import static com.library.test.Assert.assertTrue;

/**
 * BookService 테스트 - 테스트마다 새 저장소 사용
 */
public class BookServiceTest {

    /** 테스트용 독립 환경 */
    private record Env(BookService bookService, MemberService memberService, LoanService loanService) {
    }

    /** 매번 새 Repository로 환경 생성 */
    private static Env newEnv() {
        var bookRepo = new BookRepository();
        var memberRepo = new MemberRepository();
        var loanRepo = new LoanRepository();
        var bookService = new BookService(bookRepo);
        var memberService = new MemberService(memberRepo, loanRepo);
        var loanService = new LoanService(bookRepo, memberRepo, loanRepo, new LateFeePolicyFactory());
        bookService.register("Clean Code", "Robert C. Martin", "978-0-13-235088-4", Category.IT);
        bookService.register("Effective Java", "Joshua Bloch", "978-0-13-468599-1", Category.IT);
        bookService.register("코스모스", "Carl Sagan", "978-89-8371-154-7", Category.SCIENCE);
        bookService.register("소년이 온다", "한강", "978-89-364-3413-7", Category.NOVEL);
        return new Env(bookService, memberService, loanService);
    }

    public static List<TestCase> tests() {
        return List.of(
                new TestCase("도서 등록 시 ID 부여 및 대출 가능 상태", BookServiceTest::register),
                new TestCase("제목 부분 일치·대소문자 무시 검색", BookServiceTest::searchByTitle),
                new TestCase("저자 검색", BookServiceTest::searchByAuthor),
                new TestCase("카테고리 검색", BookServiceTest::searchByCategory),
                new TestCase("통합 검색(제목+저자)", BookServiceTest::searchIntegrated),
                new TestCase("도서 삭제", BookServiceTest::delete),
                new TestCase("없는 도서 조회 시 BookNotFoundException", BookServiceTest::findNotExisting),
                new TestCase("대출 중 도서 삭제 시 BookInUseException", BookServiceTest::deleteBorrowedBook)
        );
    }

    static void register() {
        Env env = newEnv();
        Book book = env.bookService().register("총, 균, 쇠", "Jared Diamond", "978-89-7041-563-0", Category.HISTORY);
        assertEquals(5L, book.getId());
        assertEquals(BookStatus.AVAILABLE, book.getStatus());
        assertTrue(book.isAvailable());
        assertEquals(5, env.bookService().findAll().size());
    }

    static void searchByTitle() {
        Env env = newEnv();
        List<Book> result = env.bookService().searchByTitle("cLeAn");
        assertEquals(1, result.size());
        assertEquals("Clean Code", result.get(0).getTitle());
        assertEquals(0, env.bookService().searchByTitle("없는제목").size());
    }

    static void searchByAuthor() {
        Env env = newEnv();
        List<Book> result = env.bookService().searchByAuthor("bloch");
        assertEquals(1, result.size());
        assertEquals("Effective Java", result.get(0).getTitle());
    }

    static void searchByCategory() {
        Env env = newEnv();
        assertEquals(2, env.bookService().searchByCategory(Category.IT).size());
        assertEquals(0, env.bookService().searchByCategory(Category.HISTORY).size());
    }

    static void searchIntegrated() {
        Env env = newEnv();
        // 저자 "Carl Sagan"에서 부분 일치 → 코스모스
        assertEquals(1, env.bookService().search("sagan").size());
        // 저자 "한강" 한글 검색
        assertEquals(1, env.bookService().search("한강").size());
        // 제목 "Java" 또는 저자 "Java" → Effective Java
        assertEquals(1, env.bookService().search("JAVA").size());
    }

    static void delete() {
        Env env = newEnv();
        env.bookService().delete(1L);
        assertEquals(3, env.bookService().findAll().size());
        assertThrows(BookNotFoundException.class, () -> env.bookService().findById(1L));
    }

    static void findNotExisting() {
        Env env = newEnv();
        BookNotFoundException e = assertThrows(BookNotFoundException.class,
                () -> env.bookService().findById(999L));
        assertTrue(e.getMessage().contains("999"), "메시지에 도서 ID가 포함되어야 합니다.");
    }

    static void deleteBorrowedBook() {
        Env env = newEnv();
        var member = env.memberService().register("테스터", "010-0000-0000", MemberGrade.REGULAR);
        env.loanService().borrow(1L, member.getId());
        assertThrows(BookInUseException.class, () -> env.bookService().delete(1L));
        assertFalse(env.bookService().findById(1L).isAvailable());
        assertEquals(4, env.bookService().findAll().size());
    }
}
