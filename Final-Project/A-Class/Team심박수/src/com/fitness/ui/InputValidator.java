// 패키지 경로: src/com/fitness/ui/InputValidator.java
package com.fitness.ui;

import com.fitness.ui.exception.InvalidInputException;

/**
 * 사용자가 입력한 문자열을 검증하고 값으로 바꾸는 공용 도우미.
 *
 * [SRP·재사용] 콘솔(ConsoleInput)과 GUI(SwingUI) 모두 이 클래스 하나로 입력을 검증한다.
 *             검증 규칙을 바꾸면 두 화면에 동시에 적용된다.
 *
 * 잘못된 입력이면 InvalidInputException을 던지고, 처리 방법(다시 묻기 / 경고창)은 각 화면이 정한다.
 */
public final class InputValidator {

    private InputValidator() { }   // 인스턴스 생성 금지 (정적 메서드만 제공)

    /** @param label 오류 메시지 앞에 붙일 항목 이름 (없으면 null) */
    public static int parseInt(String raw, String label, int min, int max) throws InvalidInputException {
        String s = requireNotEmpty(raw, label);
        int value;
        try {
            value = Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(prefix(label) + "정수만 입력할 수 있습니다. 입력값: '" + s + "'", e);
        }
        if (value < min || value > max) {
            throw new InvalidInputException(prefix(label) + min + " ~ " + max + " 사이의 값을 입력해 주세요. 입력값: " + value);
        }
        return value;
    }

    public static double parseDouble(String raw, String label, double min, double max) throws InvalidInputException {
        String s = requireNotEmpty(raw, label);
        double value;
        try {
            value = Double.parseDouble(s);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(prefix(label) + "숫자만 입력할 수 있습니다. 입력값: '" + s + "'", e);
        }
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new InvalidInputException(prefix(label) + "올바른 숫자가 아닙니다. 입력값: '" + s + "'");
        }
        if (value < min || value > max) {
            throw new InvalidInputException(prefix(label) + fmt(min) + " ~ " + fmt(max)
                    + " 사이의 값을 입력해 주세요. 입력값: " + fmt(value));
        }
        return value;
    }

    /** 선택 입력 항목: 비어 있으면 0, 값이 있으면 parseDouble과 같은 규칙으로 검증 */
    public static double parseOptionalDouble(String raw, String label, double min, double max)
            throws InvalidInputException {
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        return parseDouble(raw, label, min, max);
    }

    public static String parseText(String raw, String label) throws InvalidInputException {
        return requireNotEmpty(raw, label);
    }

    // ---- 내부 도우미 ----
    private static String requireNotEmpty(String raw, String label) throws InvalidInputException {
        String s = raw == null ? "" : raw.trim();
        if (s.isEmpty()) {
            throw new InvalidInputException(prefix(label) + "값을 입력해 주세요.");
        }
        return s;
    }

    private static String prefix(String label) {
        return label == null ? "" : "[" + label + "] ";
    }

    /** 20.0 → "20", 0.5 → "0.5" */
    private static String fmt(double v) {
        return v == Math.floor(v) ? String.valueOf((long) v) : String.valueOf(v);
    }
}
