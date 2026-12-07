// 경로: src/com/library/exception/InvalidReturnException.java
package com.library.exception;

/**
 * 잘못된 반납 요청 시 발생 (대출 기록 없음, 중복 반납, 잘못된 반납일 등)
 */
// [OOP-상속]
public class InvalidReturnException extends LibraryException {

    public InvalidReturnException(String message) {
        super(message);
    }

    /** 미반납 대출 기록이 없는 도서 */
    public static InvalidReturnException noActiveLoan(Long bookId) {
        return new InvalidReturnException("반납할 대출 기록이 없습니다. (도서 ID: " + bookId + ")");
    }
}
