package com.bank.exception;

/**
 * 화면 입력이 형식에 맞지 않는 경우(숫자가 아님, 빈 값, 1 미만 개월 수 등).
 * "입력 검증"과 "업무 규칙 위반"을 메시지 수준에서 분리하기 위한 예외.
 */
public class InvalidInputException extends BankException {

    private final String input;

    public InvalidInputException(String message) {
        this(message, "");
    }

    public InvalidInputException(String message, String input) {
        super(message);
        this.input = input;
    }

    public String getInput() { return input; }
}
