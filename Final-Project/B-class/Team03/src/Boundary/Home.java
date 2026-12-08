package Boundary;

import java.util.Objects;
import java.util.Scanner;

/** Home은 Account와 Video 메뉴를 구성 객체로 가진다. */
public final class Home extends Menu {
    private final Menu account;
    private final Menu video;
    private final UiController controller;

    public Home(Scanner input, UiController controller) {
        super(input);
        this.controller = Objects.requireNonNull(controller);
        this.account = new Account(input, controller);
        this.video = new Video(input, controller);
    }
    @Override
    public void showMenu() {
        while (true) {
            System.out.println("\n===== HOME =====");
            System.out.println(controller.isLoggedIn() ? "로그인 상태" : "로그인하지 않은 상태");
            System.out.println("1. 계정\n2. 영상\n0. 프로그램 종료");
            switch (choice()) {
                case "1": account.showMenu(); break;
                case "2": video.showMenu(); break;
                case "0": System.out.println("프로그램을 종료합니다."); return;
                default: invalid();
            }
        }
    }
}
