package console;

import java.util.Scanner;

/**
 * 콘솔 화면을 그리는 "도구"만 모은 클래스. (색상, 구분선, 배너, 안전한 입력)
 * 화면 흐름(어떤 메뉴에서 무엇을 할지)은 ConsolePrint·AdminConsole이 담당한다.
 * 객체 상태가 없으므로 전부 static 메서드 → new 없이 ConsoleHelper.printLine()처럼 사용
 */
public final class ConsoleHelper {

    // 색상 (실제로 쓰는 것만 둠)
    public static final String RESET         = "\u001B[0m";
    public static final String BOLD          = "\u001B[1m";
    public static final String CYAN          = "\u001B[36m";
    public static final String WHITE         = "\u001B[37m";
    public static final String GRAY          = "\u001B[90m";
    public static final String BRIGHT_RED    = "\u001B[91m";
    public static final String BRIGHT_GREEN  = "\u001B[92m";
    public static final String BRIGHT_YELLOW = "\u001B[93m";
    public static final String BRIGHT_CYAN   = "\u001B[96m";

    private static final String LINE = GRAY + "========================================" + RESET;

    private ConsoleHelper() { }   // 도구 모음이라 객체를 만들 필요 없음 → new 금지

    /** 입력이 끝났을 때(Ctrl+D / Ctrl+Z) 던지는 예외. 화면 쪽에서 잡아 조용히 종료한다 */
    public static class InputClosedException extends RuntimeException {
        public InputClosedException() { super("입력이 끝났습니다."); }
    }

    public static void printLine() { System.out.println(LINE); }

    public static void printBanner(String color, String title) {
        printLine();
        colorPrintln(color, title);
        printLine();
    }

    public static void colorPrintln(String color, String text) {
        System.out.println(color + text + RESET);
    }

    public static void printError(String message) {
        colorPrintln(BRIGHT_RED, "[오류] " + message);
    }

    /** 한 줄 입력. 입력이 끝났으면 InputClosedException */
    public static String readLine(Scanner scanner, String prompt) {
        System.out.print(BRIGHT_YELLOW + prompt + RESET);
        if (!scanner.hasNextLine()) {
            throw new InputClosedException();
        }
        return scanner.nextLine().trim();
    }

    /** min~max 범위의 정수를 받을 때까지 다시 묻는다 */
    public static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            String input = readLine(scanner, prompt);
            try {
                int num = Integer.parseInt(input);
                if (num >= min && num <= max) {
                    return num;
                }
                printError(min + "부터 " + max + " 사이의 숫자를 입력해 주세요.");
            } catch (NumberFormatException e) {
                printError("숫자만 입력해 주세요.");
            }
        }
    }
}
