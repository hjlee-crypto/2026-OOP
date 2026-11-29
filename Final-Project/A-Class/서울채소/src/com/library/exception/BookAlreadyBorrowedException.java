// 경로: src/com/library/exception/BookAlreadyBorrowedException.java
package com.library.exception;

import com.library.domain.Book;

/**
 * 이미 대출 중인 도서를 대출하려 할 때 발생
 */
// [OOP-상속]
public class BookAlreadyBorrowedException extends LibraryException {

    public BookAlreadyBorrowedException(Book book) {
        super("이미 대출 중인 도서입니다. (도서 ID: %d, 『%s』)"
                .formatted(book.getId(), book.getTitle()));
    }
}
