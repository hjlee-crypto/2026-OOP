package com.bank;

import com.bank.exception.BankException;
import com.bank.exception.InsufficientBalanceException;
import com.bank.model.Account;
import com.bank.service.AccountFactory;
import com.bank.service.Bank;
import com.bank.view.Console;

import java.util.List;
import java.util.Scanner;

/**
 * 진입점. 실행하면 시연 시나리오가 먼저 출력되고, 이어서 콘솔 메뉴가 뜬다.
 *
 * Main은 흐름 제어만 한다. 계산/검증/저장 로직은 갖지 않는다.
 *  - 입력 형식 검증 -> Console(입력)
 *  - 업무 규칙/계산   -> Account, InterestPolicy, Bank
 *  - 출력            -> Console(출력)
 * 사용자 입력 오류는 BankException 하나로 잡아 안내 메시지로 바꾼다.
 *
 * 기능 범위: 계좌 관리 / 입출금 / 이자 계산 (이체·고객 관리·거래내역 조회는 제외)
 */
public class Main {

    private static final Bank bank = new Bank("헬피은행");
    private static final Console console = new Console(new Scanner(System.in));

    public static void main(String[] args) {
        console.printHeader(bank.getBankName());
        List<Account> accounts = setupSampleData();
        runDemoScenario(accounts);
        runMenu(console);
    }

    // ---------------- 샘플 데이터 ----------------
    private static List<Account> setupSampleData() {
        bank.openAccount("1", "김철수", 500_000L, 0);
        bank.openAccount("2", "김철수", 3_000_000L, 12);
        bank.openAccount("3", "김철수", 300_000L, 12);
        bank.openAccount("1", "이영희", 1_200_000L, 0);
        return bank.getAllAccounts();
    }

    // ---------------- 시연 시나리오 ----------------
    private static void runDemoScenario(List<Account> accounts) {
        console.line();
        System.out.println(" [시연 시나리오]");
        console.line();

        console.printAccounts(accounts);

        Account checking = accounts.get(0);
        Account savings = accounts.get(1);

        System.out.println(" 1) 입금: " + checking.getAccountNumber() + " 에 200,000원");
        checking.deposit(200_000L);
        console.printMessage(String.format("잔액 %,d원", checking.getBalance()));

        System.out.println(" 2) 출금: " + checking.getAccountNumber() + " 에서 250,000원");
        checking.withdraw(250_000L);
        console.printMessage(String.format("잔액 %,d원", checking.getBalance()));

        System.out.println(" 3) 잔액 부족 예외 시연: 10,000,000원 출금 시도");
        try {
            checking.withdraw(10_000_000L);
        } catch (InsufficientBalanceException e) {
            console.printError(e.getMessage());
            console.printMessage("예외를 잡아 처리했고 잔액은 그대로 "
                    + String.format("%,d원", checking.getBalance()) + " 입니다.");
        }

        System.out.println(" 4) 예금 추가 입금: " + savings.getAccountNumber() + " 에 100,000원");
        savings.deposit(100_000L);
        console.printMessage(String.format("잔액 %,d원", savings.getBalance()));

        System.out.println();
        System.out.println(" 5) [다형성] List<Account> 순회 한 줄로 종류별 이자 계산");
        System.out.println("    for (Account a : accounts) a.calculateInterest();");
        for (Account account : accounts) {
            long interest = account.calculateInterest();
            System.out.printf("    - %-12s %-6s 이자 %,10d원 (금리 %.2f%%)%n",
                    account.getAccountNumber(), account.getAccountTypeName(),
                    interest, account.getInterestPolicy().getAnnualRate());
        }

        System.out.println();
        System.out.println(" 6) 이자 지급 반영");
        console.printInterestResults(bank.applyInterestToAll());

        System.out.println();
        System.out.println(" 7) 적금 중복 지급 방지 시연: 이자 계산을 한 번 더 실행");
        console.printInterestResults(bank.applyInterestToAll());
    }

    // ---------------- 콘솔 메뉴 ----------------
    private static void runMenu(Console input) {
        boolean running = true;
        while (running) {
            console.printMenu();
            String choice = input.readMenuChoice();
            try {
                switch (choice) {
                    case "1": openAccount(input); break;
                    case "2": deposit(input); break;
                    case "3": withdraw(input); break;
                    case "4": applyInterest(); break;
                    case "5": console.printAccounts(bank.getAllAccounts()); break;
                    case "0":
                        running = false;
                        console.printMessage("프로그램을 종료합니다.");
                        break;
                    default:
                        console.printError("0~5 사이의 번호를 입력하세요.");
                }
            } catch (BankException e) {
                // 사용자 입력/업무 규칙 위반은 모두 여기서 안내 메시지로 변환된다.
                console.printError(e.getMessage());
            }
        }
    }

    private static void openAccount(Console input) {
        String ownerName = input.readRequired("예금주명 > ", "예금주명");

        console.printAccountTypePrompt(bank.getFactories());
        String typeCode = input.readMenuChoice();

        // 종류 코드 검증은 Bank가 한다(없는 코드면 UnsupportedAccountTypeException).
        AccountFactory factory = bank.getFactory(typeCode);

        long amount = input.readAmount(factory.amountLabel() + " > ");
        int months = factory.requiresMonths()
                ? input.readMonths(factory.monthsLabel() + " > ")
                : 0;

        Account account = bank.openAccount(typeCode, ownerName, amount, months);
        console.printMessage("계좌가 개설되었습니다: " + account.getAccountNumber()
                + " (" + account.getAccountTypeName() + ")");
    }

    private static void deposit(Console input) {
        Account account = readAccount(input);
        account.deposit(input.readAmount("입금액 > "));
        console.printMessage(String.format("입금 완료. 잔액 %,d원", account.getBalance()));
    }

    private static void withdraw(Console input) {
        Account account = readAccount(input);
        account.withdraw(input.readAmount("출금액 > "));
        console.printMessage(String.format("출금 완료. 잔액 %,d원", account.getBalance()));
    }

    private static void applyInterest() {
        console.line();
        System.out.println(" [이자 계산] 전체 계좌 일괄 적용");
        console.line();
        console.printInterestResults(bank.applyInterestToAll());
        console.line();
    }

    private static Account readAccount(Console input) {
        return bank.findAccount(input.readRequired("계좌번호 > ", "계좌번호"));
    }
}
