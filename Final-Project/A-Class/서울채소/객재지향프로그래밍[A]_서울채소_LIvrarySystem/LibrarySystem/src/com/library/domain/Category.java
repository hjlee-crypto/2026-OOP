// 경로: src/com/library/domain/Category.java
package com.library.domain;

/**
 * 도서 카테고리
 */
public enum Category {
    NOVEL("소설"),
    SCIENCE("과학"),
    HISTORY("역사"),
    IT("IT"),
    ETC("기타");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
