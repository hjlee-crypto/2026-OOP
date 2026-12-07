// 패키지 경로: src/com/fitness/ui/exception/InvalidInputException.java
package com.fitness.ui.exception;

/**
 * 사용자가 형식에 맞지 않거나 허용 범위를 벗어난 값을 입력했을 때 발생하는 예외.
 *
 * Checked Exception(Exception 상속)으로 만들어, 입력을 해석하는 메서드를 호출하는 쪽이
 * 반드시 try-catch로 처리하도록 컴파일러가 강제한다. → "처리를 깜빡해서 프로그램이 죽는" 일을 막는다.
 */
public class InvalidInputException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }

    public InvalidInputException(String message, Throwable cause) {
        super(message, cause);
    }
}
