// 경로: src/com/library/exception/BookNotFoundException.java
package com.library.exception;

/**
 * 존재하지 않는 도서 조회 시 발생
 */
// [OOP-상속]
public class BookNotFoundException extends LibraryException {

    public BookNotFoundException(Long bookId) {
        super("도서를 찾을 수 없습니다. (도서 ID: " + bookId + ")");
    }
}
