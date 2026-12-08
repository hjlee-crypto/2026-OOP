package Boundary;

import java.util.Objects;
import java.util.Scanner;

public final class Account extends Menu {
    private final UiController controller;
    public Account(Scanner input, UiController controller) {
        super(input);
        this.controller = Objects.requireNonNull(controller);
    }
    @Override
    public void showMenu() {
        while (true) {
            System.out.println("\n===== ACCOUNT =====");
            System.out.println("1. 로그인\n2. 계정 가입\n3. 계정 삭제\n4. 로그아웃\n0. 돌아가기");
            switch (choice()) {
                case "1": credentials(false); break;
                case "2": credentials(true); break;
                case "3": deleteAccount(); break;
                case "4": showStatus("로그아웃", controller.logOut()); break;
                case "0": return;
                default: invalid();
            }
        }
    }
    private void credentials(boolean signup) {
        String action = signup ? "계정 가입" : "로그인";
        System.out.println("\n===== " + action + " =====");
        if (!signup && controller.isLoggedIn()) {
            System.out.println("이미 로그인되어 있습니다."); return;
        }
        String id = read("아이디 (0: 취소): ").trim();
        if (id.equals("0")) return;
        String nickname = signup ? read("닉네임: ").trim() : "";
        String password = read("비밀번호: ");
        if (id.isEmpty() || password.isBlank() || (signup && nickname.isEmpty())) {
            System.out.println("필수 정보를 모두 입력해주세요."); return;
        }
        showStatus(action, signup ? controller.createAccount(id, nickname, password) : controller.login(id, password));
    }
    private void deleteAccount() {
        System.out.println("\n===== 계정 삭제 =====");
        if (!controller.isLoggedIn()) {
            showStatus("계정 삭제", UiController.Status.LOGIN_REQUIRED); return;
        }
        System.out.println("현재 로그인한 계정을 삭제합니다.\n1. 삭제 확인\n0. 취소");
        String selected = choice();
        if (selected.equals("1")) showStatus("계정 삭제", controller.deleteAccount());
        else if (!selected.equals("0")) invalid();
    }
}
