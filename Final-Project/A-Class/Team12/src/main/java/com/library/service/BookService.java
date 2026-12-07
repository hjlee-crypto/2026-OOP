
package com.library.service;

import com.library.model.Book;
import com.library.model.Loan;
import com.library.repository.Repository;
import com.library.repository.LoanQueries;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * 팀원 A(도서 관리 담당).
 *
 * 도서 등록, 수정, 삭제, 검색 및 대출 가능 여부를 관리한다.
 * GUI에 의존하지 않고 Repository 인터페이스를 통해 데이터를 관리한다.
 */
public final class BookService {

    private final Repository<Book, String> books;
    private final LoanQueries loanQueries;

    public BookService(
            Repository<Book, String> books,
            Repository<Loan, String> loans) {

        this.books = Objects.requireNonNull(books, "books");
        this.loanQueries = new LoanQueries(loans);
    }

    /**
     * 전체 도서 목록을 조회한다.
     */
    public List<Book> getAllBooks() {
        return books.findAll();
    }

    /**
     * 도서 ID로 특정 도서를 조회한다.
     */
    public Optional<Book> findById(String bookId) {
        return books.findById(bookId);
    }

    /**
     * 도서를 등록한다.
     *
     * 같은 bookId가 존재하면 등록을 거부한다.
     * ISBN 중복은 허용한다.
     */
    public void registerBook(Book book) {

        Objects.requireNonNull(book, "book");

        // 동일한 도서 ID가 존재하는지 확인
        if (books.findById(book.getBookId()).isPresent()) {
            throw new IllegalStateException(
                    "이미 등록된 도서 ID입니다: " + book.getBookId()
            );
        }

        // 중복 ID가 없으면 저장
        books.save(book);
    }

    /**
     * 기존 도서 정보를 수정한다.
     *
     * bookId는 유지한다.
     * 존재하지 않는 도서는 수정할 수 없다.
     * 대출 이력이 있어도 서지 정보 수정은 허용한다.
     */
    public void updateBook(Book book) {

        Objects.requireNonNull(book, "book");

        // 수정하려는 도서가 존재하는지 확인
        if (books.findById(book.getBookId()).isEmpty()) {
            throw new IllegalArgumentException(
                    "수정할 도서를 찾을 수 없습니다: " + book.getBookId()
            );
        }

        // 기존 ID를 가진 도서 정보를 새 객체로 교체
        books.save(book);
    }

    /**
     * 도서를 삭제한다.
     *
     * 존재하지 않는 도서는 삭제할 수 없다.
     * 대출 이력이 한 번이라도 있는 도서는 삭제할 수 없다.
     * 반납 완료된 대출 이력도 삭제 거부 대상이다.
     */
    public void deleteBook(String bookId) {

        Objects.requireNonNull(bookId, "bookId");

        if (bookId.isBlank()) {
            throw new IllegalArgumentException(
                    "도서 ID는 비어 있을 수 없습니다."
            );
        }

        // 도서 존재 여부 확인
        if (books.findById(bookId).isEmpty()) {
            throw new IllegalArgumentException(
                    "삭제할 도서를 찾을 수 없습니다: " + bookId
            );
        }

        // 대출 이력이 있는 도서는 삭제 금지
        if (loanQueries.hasHistoryForBook(bookId)) {
            throw new IllegalStateException(
                    "대출 이력이 있는 도서는 삭제할 수 없습니다: " + bookId
            );
        }

        // 대출 이력이 없으면 삭제
        books.deleteById(bookId);
    }

    /**
     * 제목 또는 저자로 도서를 검색한다.
     *
     * 부분 일치를 지원하며 대소문자를 구분하지 않는다.
     * 검색어가 비어 있으면 전체 도서 목록을 반환한다.
     */
    public List<Book> searchBooks(String keyword) {

        Objects.requireNonNull(keyword, "keyword");

        // 앞뒤 공백 제거 및 대소문자 통일
        String normalizedKeyword =
                keyword.strip().toLowerCase(Locale.ROOT);

        // 빈 검색어는 전체 목록 반환
        if (normalizedKeyword.isEmpty()) {
            return getAllBooks();
        }

        // 제목 또는 저자에 검색어가 포함된 도서 검색
        return books.findAll().stream()
                .filter(book ->
                        book.getTitle()
                                .toLowerCase(Locale.ROOT)
                                .contains(normalizedKeyword)
                                ||
                                book.getAuthor()
                                        .toLowerCase(Locale.ROOT)
                                        .contains(normalizedKeyword)
                )
                .toList();
    }

    /**
     * 도서의 대출 가능 여부를 확인한다.
     *
     * 현재 미반납 대출이 존재하지 않으면 대출 가능하다.
     */
    public boolean isAvailable(String bookId) {
        Objects.requireNonNull(bookId, "bookId");

        if (bookId.isBlank()) {
            throw new IllegalArgumentException("도서 ID는 비어 있을 수 없습니다.");
        }

        if (books.findById(bookId).isEmpty()) {
            throw new IllegalArgumentException("존재하지 않는 도서입니다: " + bookId);
        }

        return !loanQueries.hasActiveLoanForBook(bookId);
    }
}
