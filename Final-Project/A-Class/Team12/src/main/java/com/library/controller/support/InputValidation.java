package com.library.controller.support;

import java.time.LocalDate;

/** Controller의 입력 변환. Model 검증과 Service 업무 규칙을 대체하지 않는다. */
public final class InputValidation {
    private InputValidation() { }

    public static String requiredText(String input, String fieldName) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException(fieldName + "을(를) 입력하세요.");
        }
        return input.strip();
    }

    public static LocalDate requiredDate(LocalDate input, String fieldName) {
        if (input == null) throw new IllegalArgumentException(fieldName + "을(를) 선택하세요.");
        return input;
    }

    public static int publicationYear(String input) {
        var value = requiredText(input, "출판 연도");
        final int year;
        try {
            year = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("출판 연도는 1~9999 사이 정수로 입력하세요.", e);
        }
        if (year < 1 || year > 9999) {
            throw new IllegalArgumentException("출판 연도는 1~9999 사이 정수로 입력하세요.");
        }
        return year;
    }
}
