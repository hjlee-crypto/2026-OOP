package com.library;

import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.repository.InMemoryRepository;
import com.library.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static com.library.support.DomainAssertions.*;

class BookServiceTest {

    private InMemoryRepository<Book, String> books;
    private InMemoryRepository<Member, String> members;
    private InMemoryRepository<Loan, String> loans;

    private ApplicationContext context;
    private BookService service;

    @BeforeEach
    void setUp() {
        // 테스트마다 새로운 저장소 생성
        books = new InMemoryRepository<>(Book::getBookId);
        members = new InMemoryRepository<>(Member::getMemberId);
        loans = new InMemoryRepository<>(Loan::getLoanId);

        // 실제 프로그램과 동일하게 Repository 주입
        context = new ApplicationContext(books, members, loans);
        service = context.getBookService();
    }

    // 테스트용 도서 생성 메서드
    private Book createBook(
            String bookId,
            String isbn,
            String title,
            String author) {

        return new Book(
                bookId,
                isbn,
                title,
                author,
                "테스트 출판사",
                2026
        );
    }

    // 1. 도서 등록 테스트
    @Test
    void registerBookSuccessfully() {
        Book book = createBook(
                "B001", "ISBN001", "자바 프로그래밍", "홍길동"
        );

        service.registerBook(book);

        assertTrue(books.findById("B001").isPresent());
        assertBookState(book, service.findById("B001").orElseThrow());
    }

    // 2. 중복된 도서 ID 등록 거부 테스트
    @Test
    void registerBookWithDuplicateIdThrowsException() {
        Book firstBook = createBook(
                "B001", "ISBN001", "자바 기초", "홍길동"
        );

        Book duplicateBook = createBook(
                "B001", "ISBN002", "파이썬 기초", "김철수"
        );

        service.registerBook(firstBook);

        assertThrows(
                IllegalStateException.class,
                () -> service.registerBook(duplicateBook)
        );

        // 기존 도서 정보가 유지되는지 확인
        assertEquals(
                "자바 기초",
                books.findById("B001").orElseThrow().getTitle()
        );
    }

    // 3. ISBN이 같아도 도서 ID가 다르면 등록 허용 테스트
    @Test
    void registerBooksWithSameIsbnButDifferentIds() {
        Book firstBook = createBook(
                "B001", "ISBN001", "자바 프로그래밍", "홍길동"
        );

        Book secondBook = createBook(
                "B002", "ISBN001", "자바 프로그래밍", "홍길동"
        );

        service.registerBook(firstBook);
        service.registerBook(secondBook);

        assertEquals(2, service.getAllBooks().size());
    }

    // 4. 도서 수정 성공 테스트
    @Test
    void updateBookSuccessfully() {
        Book originalBook = createBook(
                "B001", "ISBN001", "자바 기초", "홍길동"
        );

        service.registerBook(originalBook);

        Book updatedBook = createBook(
                "B001", "ISBN002", "자바 고급", "김철수"
        );

        service.updateBook(updatedBook);

        Book result = service.findById("B001").orElseThrow();

        assertEquals("B001", result.getBookId());
        assertEquals("자바 고급", result.getTitle());
        assertEquals("김철수", result.getAuthor());
        assertEquals("ISBN002", result.getIsbn());
    }

    // 5. 존재하지 않는 도서 수정 거부 테스트
    @Test
    void updateNonExistingBookThrowsException() {
        Book book = createBook(
                "B999", "ISBN999", "없는 도서", "홍길동"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.updateBook(book)
        );

        assertTrue(service.getAllBooks().isEmpty());
    }

    // 6. 도서 삭제 성공 테스트
    @Test
    void deleteBookSuccessfully() {
        Book book = createBook(
                "B001", "ISBN001", "자바 기초", "홍길동"
        );

        service.registerBook(book);
        service.deleteBook("B001");

        assertTrue(service.findById("B001").isEmpty());
        assertTrue(service.getAllBooks().isEmpty());
    }

    // 7. 존재하지 않는 도서 삭제 거부 테스트
    @Test
    void deleteNonExistingBookThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.deleteBook("B999")
        );
    }

    // 8. 대출 중인 도서 삭제 거부 테스트
    @Test
    void deleteBookWithActiveLoanThrowsException() {
        Book book = createBook(
                "B001", "ISBN001", "자바 기초", "홍길동"
        );

        service.registerBook(book);

        Loan activeLoan = new Loan(
                "L001",
                "B001",
                "M001",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 14)
        );

        loans.save(activeLoan);

        assertThrows(
                IllegalStateException.class,
                () -> service.deleteBook("B001")
        );

        // 삭제 거부 후에도 도서가 유지되는지 확인
        assertTrue(service.findById("B001").isPresent());
    }

    // 9. 반납 완료된 대출 이력이 있는 도서 삭제 거부 테스트
    @Test
    void deleteBookWithReturnedLoanHistoryThrowsException() {
        Book book = createBook(
                "B001", "ISBN001", "자바 기초", "홍길동"
        );

        service.registerBook(book);

        Loan returnedLoan = new Loan(
                "L001",
                "B001",
                "M001",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 14),
                LocalDate.of(2026, 1, 10)
        );

        loans.save(returnedLoan);

        assertThrows(
                IllegalStateException.class,
                () -> service.deleteBook("B001")
        );

        assertTrue(service.findById("B001").isPresent());
    }

    // 10. 제목으로 도서 검색 테스트
    @Test
    void searchBooksByTitle() {
        service.registerBook(createBook(
                "B001", "ISBN001", "자바 프로그래밍", "홍길동"
        ));

        service.registerBook(createBook(
                "B002", "ISBN002", "파이썬 기초", "김철수"
        ));

        List<Book> result = service.searchBooks("자바");

        assertEquals(1, result.size());
        assertEquals("B001", result.get(0).getBookId());
    }

    // 11. 저자로 도서 검색 테스트
    @Test
    void searchBooksByAuthor() {
        service.registerBook(createBook(
                "B001", "ISBN001", "자바 프로그래밍", "Hong Gil Dong"
        ));

        service.registerBook(createBook(
                "B002", "ISBN002", "파이썬 기초", "Kim"
        ));

        List<Book> result = service.searchBooks("Hong");

        assertEquals(1, result.size());
        assertEquals("B001", result.get(0).getBookId());
    }

    // 12. 대소문자를 구분하지 않는 검색 테스트
    @Test
    void searchBooksIgnoresCase() {
        service.registerBook(createBook(
                "B001", "ISBN001", "Java Programming", "Hong"
        ));

        List<Book> result = service.searchBooks("JAVA");

        assertEquals(1, result.size());
    }

    // 13. 빈 검색어 입력 시 전체 도서 반환 테스트
    @Test
    void searchBooksWithBlankKeywordReturnsAllBooks() {
        service.registerBook(createBook(
                "B001", "ISBN001", "자바 기초", "홍길동"
        ));

        service.registerBook(createBook(
                "B002", "ISBN002", "파이썬 기초", "김철수"
        ));

        List<Book> result = service.searchBooks(" ");

        assertEquals(2, result.size());
    }

    // 14. 외부 Repository 변경 사항도 Service 조회에 반영되는지 테스트
    @Test
    void readsInjectedRepositoryRatherThanPrivateDataCopy() {
        Book book = createBook(
                "B001", "ISBN001", "자바 기초", "홍길동"
        );

        books.save(book);

        assertBookStates(
                List.of(book),
                service.getAllBooks()
        );

        assertBookState(
                book,
                service.findById("B001").orElseThrow()
        );

        books.deleteById("B001");

        assertTrue(service.getAllBooks().isEmpty());
        assertTrue(service.findById("B001").isEmpty());
    }

    @Test
    void availableBookReturnsTrue() {
        var books = new InMemoryRepository<Book, String>(Book::getBookId);
        var loans = new InMemoryRepository<Loan, String>(Loan::getLoanId);
        var service = new BookService(books, loans);

        books.save(new Book(
                "b1", "isbn1", "테스트 도서", "저자", "출판사", 2026
        ));

        assertTrue(service.isAvailable("b1"));
    }

    @Test
    void bookWithActiveLoanReturnsFalse() {
        var books = new InMemoryRepository<Book, String>(Book::getBookId);
        var loans = new InMemoryRepository<Loan, String>(Loan::getLoanId);
        var service = new BookService(books, loans);

        books.save(new Book(
                "b1", "isbn1", "테스트 도서", "저자", "출판사", 2026
        ));

        loans.save(new Loan(
                "l1", "b1", "m1",
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 15)
        ));

        assertFalse(service.isAvailable("b1"));
    }

    @Test
    void bookWithReturnedLoanReturnsTrue() {
        var books = new InMemoryRepository<Book, String>(Book::getBookId);
        var loans = new InMemoryRepository<Loan, String>(Loan::getLoanId);
        var service = new BookService(books, loans);

        books.save(new Book(
                "b1", "isbn1", "테스트 도서", "저자", "출판사", 2026
        ));

        loans.save(new Loan(
                "l1", "b1", "m1",
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 15),
                LocalDate.of(2026, 11, 10)
        ));

        assertTrue(service.isAvailable("b1"));
    }

    @Test
    void invalidIdsAndNullArgumentsPreserveBookAndLoanState() {
        var book = createBook("B001", "ISBN001", "원본", "저자");
        service.registerBook(book);
        var before = service.getAllBooks();
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> service.deleteBook(" ")),
                () -> assertThrows(IllegalArgumentException.class, () -> service.isAvailable(" ")),
                () -> assertThrows(NullPointerException.class, () -> service.deleteBook(null)),
                () -> assertThrows(NullPointerException.class, () -> service.isAvailable(null)),
                () -> assertThrows(NullPointerException.class, () -> service.registerBook(null)),
                () -> assertThrows(NullPointerException.class, () -> service.updateBook(null)),
                () -> assertThrows(NullPointerException.class, () -> service.searchBooks(null)),
                () -> assertThrows(NullPointerException.class, () -> service.findById(null)));
        assertBookStates(before, service.getAllBooks());
        assertTrue(loans.findAll().isEmpty());
    }

    @Test
    void unavailableBookIdThrowsException() {
        var books = new InMemoryRepository<Book, String>(Book::getBookId);
        var loans = new InMemoryRepository<Loan, String>(Loan::getLoanId);
        var service = new BookService(books, loans);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.isAvailable("unknown")
        );
    }

}
