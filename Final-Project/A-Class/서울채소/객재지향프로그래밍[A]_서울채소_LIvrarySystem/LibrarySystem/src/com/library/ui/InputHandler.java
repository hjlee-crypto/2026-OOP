// 경로: src/com/library/ui/InputHandler.java
package com.library.ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.function.Function;

/**
 * 콘솔 입력 처리 - 잘못된 입력은 재입력 요청
 */
// [SOLID-SRP] 사용자 입력 읽기와 검증만 담당
public class InputHandler {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // [OOP-캡슐화] Scanner를 내부에 숨김
    private final Scanner scanner;

    public InputHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    /** 한 줄 읽기 (앞뒤 공백 제거) */
    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /** 비어 있지 않은 문자열 입력 */
    public String readString(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("  ↳ 값을 입력해주세요.");
        }
    }

    /** 정수 입력 */
    public int readInt(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("  ↳ 숫자를 입력해주세요.");
            }
        }
    }

    /** 범위 내 정수 입력 */
    public int readInt(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.printf("  ↳ %d ~ %d 사이의 숫자를 입력해주세요.%n", min, max);
        }
    }

    /** 양수 ID 입력 */
    public long readId(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                long value = Long.parseLong(input);
                if (value > 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // 아래에서 재입력 요청
            }
            System.out.println("  ↳ 1 이상의 숫자 ID를 입력해주세요.");
        }
    }

    /** 날짜 입력 (yyyy-MM-dd) */
    public LocalDate readDate(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return LocalDate.parse(input, DATE_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("  ↳ 날짜 형식이 올바르지 않습니다. (예: 2026-01-31)");
            }
        }
    }

    /** Enum 값 번호로 선택 */
    public <E extends Enum<E>> E readEnum(String title, Class<E> enumType, Function<E, String> labeler) {
        E[] values = enumType.getEnumConstants();
        System.out.println(title);
        for (int i = 0; i < values.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, labeler.apply(values[i]));
        }
        int choice = readInt("선택 > ", 1, values.length);
        return values[choice - 1];
    }

    /** Y/N 확인 */
    public boolean confirm(String prompt) {
        while (true) {
            String input = readLine(prompt + " (y/n) > ").toLowerCase();
            switch (input) {
                case "y", "yes" -> {
                    return true;
                }
                case "n", "no" -> {
                    return false;
                }
                default -> System.out.println("  ↳ y 또는 n을 입력해주세요.");
            }
        }
    }
}
