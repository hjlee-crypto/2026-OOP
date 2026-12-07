// 경로: src/com/library/exception/BookInUseException.java
package com.library.exception;

/**
 * 대출 중인 도서 또는 대출 중인 도서가 있는 회원을 삭제하려 할 때 발생
 */
// [OOP-상속]
public class BookInUseException extends LibraryException {

    public BookInUseException(String message) {
        super(message);
    }

    /** 대출 중인 도서 삭제 시도 */
    public static BookInUseException forBook(Long bookId, String title) {
        return new BookInUseException(
                "대출 중인 도서는 삭제할 수 없습니다. (도서 ID: %d, 『%s』)".formatted(bookId, title));
    }

    /** 대출 중인 도서가 있는 회원 삭제 시도 */
    public static BookInUseException forMember(Long memberId, String name, int loanCount) {
        return new BookInUseException(
                "대출 중인 도서가 있는 회원은 삭제할 수 없습니다. (회원 ID: %d, %s, 대출 %d권)"
                        .formatted(memberId, name, loanCount));
    }
}
