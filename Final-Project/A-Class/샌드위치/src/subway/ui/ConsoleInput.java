package subway.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** 콘솔 입력과 입력값 검증을 담당. 잘못된 입력이면 다시 묻는다. */
public class ConsoleInput {

    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            String line = readLine(prompt);
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // 아래 안내 후 다시 입력
            }
            System.out.println("  ! " + min + "~" + max + " 사이의 숫자를 입력해 주세요.");
        }
    }

    /** "1,3,5" 형식의 여러 번호. 엔터만 누르면 빈 목록. */
    public List<Integer> readNumbers(String prompt, int min, int max) {
        while (true) {
            String line = readLine(prompt);
            if (line.isEmpty()) {
                return List.of();
            }
            try {
                List<Integer> result = new ArrayList<>();
                for (String token : line.split(",")) {
                    int value = Integer.parseInt(token.trim());
                    if (value < min || value > max) {
                        throw new NumberFormatException();
                    }
                    result.add(value);
                }
                return result;
            } catch (NumberFormatException e) {
                System.out.println("  ! 쉼표로 구분된 " + min + "~" + max + " 사이의 숫자를 입력해 주세요.");
            }
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            String line = readLine(prompt + " (y/n) > ").toLowerCase();
            if (line.equals("y")) {
                return true;
            }
            if (line.equals("n")) {
                return false;
            }
            System.out.println("  ! y 또는 n을 입력해 주세요.");
        }
    }
}
