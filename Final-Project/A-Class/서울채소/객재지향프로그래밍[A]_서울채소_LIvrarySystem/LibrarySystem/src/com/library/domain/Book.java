// 경로: src/com/library/domain/Book.java
package com.library.domain;

import java.util.Objects;

/**
 * 도서 엔티티
 */
// [SOLID-SRP] 도서 정보와 도서 자신의 상태 전이만 책임
public class Book implements Loanable {

    // [OOP-캡슐화] 모든 필드 private, setter 없음
    private final Long id;
    private final String title;
    private final String author;
    private final String isbn;
    private final Category category;
    private BookStatus status;

    public Book(Long id, String title, String author, String isbn, Category category) {
        this.id = Objects.requireNonNull(id, "도서 ID는 필수입니다.");
        this.title = requireText(title, "제목");
        this.author = requireText(author, "저자");
        this.isbn = requireText(isbn, "ISBN");
        this.category = Objects.requireNonNull(category, "카테고리는 필수입니다.");
        this.status = BookStatus.AVAILABLE;
    }

    /** 빈 문자열 검증 */
    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + "은(는) 비어 있을 수 없습니다.");
        }
        return value.trim();
    }

    // [OOP-다형성] Loanable 인터페이스 구현
    @Override
    public boolean isAvailable() {
        return status == BookStatus.AVAILABLE;
    }

    // [OOP-캡슐화] 상태 변경은 이 메서드로만 가능
    @Override
    public void markBorrowed() {
        if (!isAvailable()) {
            throw new IllegalStateException("이미 대출 중인 도서입니다. (ID: " + id + ")");
        }
        this.status = BookStatus.BORROWED;
    }

    // [OOP-캡슐화] 상태 변경은 이 메서드로만 가능
    @Override
    public void markReturned() {
        if (isAvailable()) {
            throw new IllegalStateException("대출 중이 아닌 도서입니다. (ID: " + id + ")");
        }
        this.status = BookStatus.AVAILABLE;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public Category getCategory() {
        return category;
    }

    public BookStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "[%d] 『%s』 %s | ISBN %s | %s | %s"
                .formatted(id, title, author, isbn, category.getLabel(), status.getLabel());
    }
}
