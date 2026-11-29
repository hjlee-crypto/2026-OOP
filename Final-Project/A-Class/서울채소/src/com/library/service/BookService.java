// 경로: src/com/library/service/BookService.java
package com.library.service;

import com.library.domain.Book;
import com.library.domain.Category;
import com.library.exception.BookInUseException;
import com.library.exception.BookNotFoundException;
import com.library.repository.Repository;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * 도서 관리 서비스 (등록·삭제·조회·검색)
 */
// [SOLID-SRP] 도서 관련 비즈니스 로직만 담당
// [OOP-다형성] Searchable<Book> 구현
public class BookService implements Searchable<Book> {

    // [SOLID-DIP] 구현체가 아닌 Repository 인터페이스에 의존, 생성자 주입
    private final Repository<Book, Long> bookRepository;
    private final AtomicLong sequence;

    public BookService(Repository<Book, Long> bookRepository) {
        this.bookRepository = Objects.requireNonNull(bookRepository);
        long maxId = bookRepository.findAll().stream().mapToLong(Book::getId).max().orElse(0);
        this.sequence = new AtomicLong(maxId);
    }

    /** 도서 등록 */
    public Book register(String title, String author, String isbn, Category category) {
        Book book = new Book(sequence.incrementAndGet(), title, author, isbn, category);
        return bookRepository.save(book);
    }

    /** 도서 삭제 - 대출 중이면 예외 */
    public void delete(Long bookId) {
        Book book = findById(bookId);
        if (!book.isAvailable()) {
            throw BookInUseException.forBook(book.getId(), book.getTitle());
        }
        bookRepository.delete(bookId);
    }

    /** 전체 도서 조회 */
    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    /** ID로 도서 조회 - 없으면 예외 */
    public Book findById(Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));
    }

    /** 제목+저자 통합 검색 */
    @Override
    public List<Book> search(String keyword) {
        return filter(book -> containsIgnoreCase(book.getTitle(), keyword)
                || containsIgnoreCase(book.getAuthor(), keyword));
    }

    /** 제목 검색 */
    public List<Book> searchByTitle(String keyword) {
        return searchByField(Book::getTitle, keyword);
    }

    /** 저자 검색 */
    public List<Book> searchByAuthor(String keyword) {
        return searchByField(Book::getAuthor, keyword);
    }

    /** ISBN 검색 */
    public List<Book> searchByIsbn(String keyword) {
        return searchByField(Book::getIsbn, keyword);
    }

    /** 카테고리 검색 */
    public List<Book> searchByCategory(Category category) {
        return filter(book -> book.getCategory() == category);
    }

    /** 특정 필드 부분 일치 검색 */
    private List<Book> searchByField(Function<Book, String> field, String keyword) {
        return filter(book -> containsIgnoreCase(field.apply(book), keyword));
    }

    /** 조건 필터링 (Stream API) */
    private List<Book> filter(Predicate<Book> condition) {
        return bookRepository.findAll().stream()
                .filter(condition)
                .toList();
    }

    /** 부분 일치 + 대소문자 무시 */
    private static boolean containsIgnoreCase(String source, String keyword) {
        if (source == null || keyword == null || keyword.isBlank()) {
            return false;
        }
        return source.toLowerCase(Locale.ROOT).contains(keyword.trim().toLowerCase(Locale.ROOT));
    }
}
