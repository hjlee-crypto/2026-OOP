// 패키지 경로: src/com/fitness/ui/ConsoleInput.java
package com.fitness.ui;

import com.fitness.ui.exception.InvalidInputException;

import java.util.Scanner;

/**
 * Scanner로 한 줄씩 읽고, 올바른 값이 들어올 때까지 다시 묻는 콘솔 입력 도우미.
 *
 * [SRP] "콘솔에서 읽고 다시 묻기"만 책임진다.
 *       값이 올바른지 판단하는 규칙은 InputValidator에 있다 (GUI와 공유).
 *       → 잘못된 값이면 InvalidInputException이 발생하고, 여기서 try-catch로 잡아 재입력을 요청한다.
 */
public class ConsoleInput {

    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                return InputValidator.parseInt(readLine(prompt), null, min, max);
            } catch (InvalidInputException e) {
                printError(e);
            }
        }
    }

    public double readDouble(String prompt, double min, double max) {
        while (true) {
            try {
                return InputValidator.parseDouble(readLine(prompt), null, min, max);
            } catch (InvalidInputException e) {
                printError(e);
            }
        }
    }

    /** 선택 입력: 엔터만 누르면 0 */
    public double readOptionalDouble(String prompt, double min, double max) {
        while (true) {
            try {
                return InputValidator.parseOptionalDouble(readLine(prompt), null, min, max);
            } catch (InvalidInputException e) {
                printError(e);
            }
        }
    }

    public String readText(String prompt) {
        while (true) {
            try {
                return InputValidator.parseText(readLine(prompt), null);
            } catch (InvalidInputException e) {
                printError(e);
            }
        }
    }

    /** 입력 스트림이 끝나면(Ctrl+D 등) NoSuchElementException이 발생하며, ConsoleUI가 처리한다. */
    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private void printError(InvalidInputException e) {
        System.out.println("  ⚠ " + e.getMessage());
    }
}
