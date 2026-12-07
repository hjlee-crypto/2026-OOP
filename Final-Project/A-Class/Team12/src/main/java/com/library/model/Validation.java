package com.library.model;

import java.util.Objects;

/** Model 내부에서만 사용하는 공통 검증. */
final class Validation {
    private Validation() { }

    static String requiredText(String value, String field) {
        Objects.requireNonNull(value, field + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.strip();
    }
}
