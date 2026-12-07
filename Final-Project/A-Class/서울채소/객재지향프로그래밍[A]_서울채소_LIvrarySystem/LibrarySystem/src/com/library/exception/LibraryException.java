// 경로: src/com/library/exception/LibraryException.java
package com.library.exception;

/**
 * 도서관 시스템 커스텀 예외의 공통 부모
 */
// [OOP-상속] 모든 커스텀 예외가 상속하여 UI에서 한 번에 처리 가능
public class LibraryException extends RuntimeException {

    public LibraryException(String message) {
        super(message);
    }
}
