package com.bank.view;

import com.bank.exception.InvalidInputException;
import com.bank.model.Account;
import com.bank.service.AccountFactory;
import com.bank.service.Bank;

import java.util.List;
import java.util.Scanner;

/**
 * 콘솔 입출력 담당. 계산 로직은 없다.
 *
 * 출력(print*)과 입력 검증(read*)을 한 클래스에 모아 화면 관련 클래스를 하나로 줄였다.
 * 검증 규칙이 한 곳에 있으므로 모든 메뉴가 같은 안내 메시지를 받는다.
 */
public class Console {

    private final Scanner scanner;

    public Console(Scanner scanner) {
        this.scanner = scanner;
    }

    // ---------------- 출력 ----------------
    public void printHeader(String bankName) {
        line();
        System.out.println("  " + bankName + " - 계좌 관리 시스템");
        line();
    }

    public void printMenu() {
        System.out.println();
        System.out.println("[메뉴]");
        System.out.println(" 1. 계좌 개설     2. 입금      3. 출금");
        System.out.println(" 4. 이자 계산     5. 전체 계좌 조회      0. 종료");
        System.out.print("선택 > ");
    }

    /**
     * 계좌 종류 선택 안내. 등록된 상품 목록에서 문구를 만들기 때문에
     * 새 상품을 추가해도 화면 코드를 고칠 필요가 없다.
     */
    public void printAccountTypePrompt(List<AccountFactory> factories) {
        StringBuilder sb = new StringBuilder("계좌 종류 (");
        for (int i = 0; i < factories.size(); i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(factories.get(i).typeCode())
              .append(':')
              .append(factories.get(i).typeName());
        }
        sb.append(") > ");
        System.out.print(sb);
    }

    public void printAccounts(List<Account> accounts) {
        line();
        System.out.println(" [전체 계좌 목록] 총 " + accounts.size() + "건");
        line();
        System.out.printf(" %-12s | %-6s | %-10s | %-16s | %s%n",
                "계좌번호", "종류", "예금주", "잔액", "연이율");
        line();
        for (Account account : accounts) {
            System.out.println(" " + account);
        }
        line();
    }

    public void printInterestResult(Account account, long interest) {
        System.out.printf("  %s(%s) 이자 %,d원 -> 잔액 %,d원%n",
                account.getAccountNumber(), account.getAccountTypeName(),
                interest, account.getBalance());
    }

    /** 이자 일괄 처리 결과 출력. 이미 지급된 1회 지급 상품은 사유를 함께 보여준다. */
    public void printInterestResults(List<Bank.InterestResult> results) {
        for (Bank.InterestResult result : results) {
            Account account = result.getAccount();
            if (!result.isPaid() && account.getInterestPolicy().isPayableOnce()
                    && account.isInterestPaid()) {
                System.out.printf("  %s(%s) 이자 0원 -> 이미 지급 완료된 상품입니다(중복 지급 방지)%n",
                        account.getAccountNumber(), account.getAccountTypeName());
            } else {
                printInterestResult(account, result.getInterest());
            }
        }
    }

    public void printMessage(String message) {
        System.out.println(" >> " + message);
    }

    public void printError(String message) {
        System.out.println(" !! " + message);
    }

    public void line() {
        System.out.println("---------------------------------------------------------------");
    }

    // ---------------- 입력 ----------------
    /** 한 줄 읽기. 더 읽을 입력이 없으면 null. */
    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    /** 빈 값이면 안 되는 문자열 입력. */
    public String readRequired(String prompt, String fieldName) {
        String value = readLine(prompt);
        if (value == null || value.isEmpty()) {
            throw new InvalidInputException(fieldName + "을(를) 입력해야 합니다.");
        }
        return value;
    }

    /** 메뉴 번호 등 단순 문자열 입력(검증 없음). */
    public String readMenuChoice() {
        if (!scanner.hasNextLine()) {
            return "0";
        }
        return scanner.nextLine().trim();
    }

    /**
     * 금액 입력. 쉼표/원 표기는 허용하고, 숫자가 아니거나 0원 이하이면 안내 메시지와 함께 예외.
     */
    public long readAmount(String prompt) {
        String raw = readLine(prompt);
        if (raw == null || raw.isEmpty()) {
            throw new InvalidInputException("금액을 입력해야 합니다.");
        }
        String cleaned = raw.replace(",", "").replace("원", "").trim();
        long value;
        try {
            value = Long.parseLong(cleaned);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("금액은 숫자로 입력하세요. (입력값: " + raw + ")", raw);
        }
        if (value <= 0) {
            throw new InvalidInputException("금액은 0원보다 커야 합니다. (입력값: " + raw + ")", raw);
        }
        return value;
    }

    /** 개월 수 입력. 1 이상의 정수만 허용. */
    public int readMonths(String prompt) {
        String raw = readLine(prompt);
        if (raw == null || raw.isEmpty()) {
            throw new InvalidInputException("개월 수를 입력해야 합니다.");
        }
        int value;
        try {
            value = Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("개월 수는 숫자로 입력하세요. (입력값: " + raw + ")", raw);
        }
        if (value <= 0) {
            throw new InvalidInputException("개월 수는 1 이상이어야 합니다. (입력값: " + raw + ")", raw);
        }
        return value;
    }
}
