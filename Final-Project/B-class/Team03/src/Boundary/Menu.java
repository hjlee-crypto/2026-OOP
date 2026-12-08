package Boundary;

import java.util.Objects;
import java.util.Scanner;

/** 모든 화면이 공유하는 입출력 기능. */
public abstract class Menu {
    private final Scanner input;
    protected Menu(Scanner input) { this.input = Objects.requireNonNull(input); }
    protected final String read(String prompt) {
        System.out.print(prompt);
        return input.nextLine();
    }
    protected final String choice() { return read("메뉴 선택: ").trim(); }
    protected final void invalid() { System.out.println("잘못된 메뉴입니다. 다시 선택해주세요."); }
    protected final void showStatus(String action, UiController.Status status) {
        switch (status) {
            case SUCCESS: System.out.println(action + " 성공"); break;
            case FAILED: System.out.println(action + " 실패"); break;
            case UNAVAILABLE: System.out.println(action + " 기능은 아직 Controller에 구현되지 않았습니다."); break;
            case LOGIN_REQUIRED: System.out.println("로그인이 필요합니다."); break;
            case ALREADY_SUBSCRIBED: System.out.println("이미 구독한 채널입니다."); break;
        }
    }
    public abstract void showMenu();
}
