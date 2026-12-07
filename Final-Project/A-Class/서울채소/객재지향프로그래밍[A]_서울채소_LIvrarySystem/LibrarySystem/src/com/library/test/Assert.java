// 경로: src/com/library/test/Assert.java
package com.library.test;

import java.util.Objects;

/**
 * JUnit 없이 사용하는 간단한 단언 도구
 */
// [SOLID-SRP] 검증 실패 시 AssertionError를 던지는 역할만 담당
public final class Assert {

    private Assert() {
    }

    /** 두 값이 같은지 검증 */
    public static void assertEquals(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("기대값 <" + expected + ">, 실제값 <" + actual + ">");
        }
    }

    /** 조건이 참인지 검증 */
    public static void assertTrue(boolean condition) {
        assertTrue(condition, "조건이 true여야 합니다.");
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    /** 조건이 거짓인지 검증 */
    public static void assertFalse(boolean condition) {
        assertFalse(condition, "조건이 false여야 합니다.");
    }

    public static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }

    /** 지정한 예외가 발생하는지 검증하고 발생한 예외를 반환 */
    public static <T extends Throwable> T assertThrows(Class<T> expectedType, Runnable executable) {
        try {
            executable.run();
        } catch (Throwable actual) {
            if (expectedType.isInstance(actual)) {
                return expectedType.cast(actual);
            }
            throw new AssertionError("기대 예외 <" + expectedType.getSimpleName()
                    + ">, 실제 예외 <" + actual.getClass().getSimpleName() + ": " + actual.getMessage() + ">");
        }
        throw new AssertionError("기대 예외 <" + expectedType.getSimpleName() + ">가 발생하지 않았습니다.");
    }
}
