// 경로: src/com/library/domain/BookStatus.java
package com.library.domain;

/**
 * 도서 상태
 */
public enum BookStatus {
    AVAILABLE("대출 가능"),
    BORROWED("대출 중");

    private final String label;

    BookStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
