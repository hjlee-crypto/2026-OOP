import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

final class Login {
    private final Map<String, Account> accounts = new LinkedHashMap<>();

    void run(ProductDB products, Scanner input) {
        while (true) {
            TerminalScreen.show("쇼핑몰", List.of("1. 로그인", "2. 회원가입", "3. 종료"));
            try {
                switch (TerminalScreen.read(input, "메뉴 선택")) {
                    case "3", "0" -> { return; }
                    case "1" -> {
                        TerminalScreen.show("로그인", List.of("아이디와 비밀번호를 입력하세요."));
                        Account current = authenticate(read(input, "아이디"), read(input, "비밀번호"));
                        new ShopMenu(current, products, input).run();
                    }
                    case "2" -> {
                        TerminalScreen.show("회원가입", List.of("새 계정 정보를 입력하세요."));
                        String id = read(input, "아이디");
                        String name = read(input, "이름");
                        register(id, read(input, "비밀번호"), name);
                        TerminalScreen.show("회원가입", List.of("가입 완료. 로그인해 주세요."));
                        TerminalScreen.pause(input);
                    }
                    default -> {
                        TerminalScreen.show("안내", List.of("메뉴 번호를 확인해 주세요."));
                        TerminalScreen.pause(input);
                    }
                }
            } catch (IllegalArgumentException | ArithmeticException error) {
                TerminalScreen.show("입력 확인", List.of(error.getMessage()));
                TerminalScreen.pause(input);
            } catch (NoSuchElementException end) {
                return;
            }
        }
    }

    Account register(String id, String password, String name) {
        Account account = new Account(id.trim(), password, name.trim());
        if (accounts.putIfAbsent(account.getAccountId(), account) != null) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }
        return account;
    }

    boolean hasAccount(String id) { return accounts.containsKey(id); }

    private Account authenticate(String id, String password) {
        Account account = accounts.get(id.trim());
        if (account == null || !account.verifyPassword(password)) {
            throw new IllegalArgumentException("아이디 또는 비밀번호를 확인하세요.");
        }
        return account;
    }

    private static String read(Scanner input, String label) {
        return TerminalScreen.read(input, label);
    }
}