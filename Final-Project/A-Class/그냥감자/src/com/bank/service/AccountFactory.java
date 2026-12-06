package com.bank.service;

import com.bank.exception.InvalidInputException;
import com.bank.model.Account;
import com.bank.model.CheckingAccount;
import com.bank.model.InstallmentAccount;
import com.bank.model.SavingsAccount;

/**
 * [OCP] 새 계좌 종류를 추가할 때 구현하는 확장 지점.
 *
 * 새 상품을 넣으려면 이 인터페이스 구현체 하나를 만들고 Bank 생성자에서 register() 한 줄만 추가한다.
 * Bank / Account / Console / Main 은 한 줄도 고치지 않는다.
 * 화면에 필요한 문구(종류명, 금액 항목명, 개월 수 필요 여부)도 상품이 스스로 제공한다.
 *
 * 파일 수를 줄이기 위해 기본 상품 3종의 생성 규칙은 이 인터페이스의 중첩 클래스로 모아 두었다.
 */
public interface AccountFactory {

    /** 화면에서 선택하는 종류 코드(예: "1") */
    String typeCode();

    /** 화면 표시용 종류 이름(예: "입출금") */
    String typeName();

    /** 계좌번호 접두어(예: "C") */
    String numberPrefix();

    /** 개설 시 입력받을 금액 항목의 이름 */
    default String amountLabel() {
        return "최초 입금액";
    }

    /** 개설 시 개월 수 입력이 필요한 상품인지 */
    default boolean requiresMonths() {
        return false;
    }

    /** 개설 시 입력받을 개월 수 항목의 이름 */
    default String monthsLabel() {
        return "가입 개월 수";
    }

    /**
     * 실제 계좌 객체 생성. 값 검증은 각 상품이 책임진다.
     * @param months 개월 수가 필요 없는 상품은 0으로 전달된다.
     */
    Account create(String accountNumber, String ownerName, long amount, int months);

    /** 입출금 계좌 생성 규칙. */
    class Checking implements AccountFactory {

        @Override
        public String typeCode() { return "1"; }

        @Override
        public String typeName() { return "입출금"; }

        @Override
        public String numberPrefix() { return "C"; }

        @Override
        public Account create(String accountNumber, String ownerName, long amount, int months) {
            return new CheckingAccount(accountNumber, ownerName, amount);
        }
    }

    /** 예금 계좌 생성 규칙. 개월 수가 1 이상이어야 한다. */
    class Savings implements AccountFactory {

        @Override
        public String typeCode() { return "2"; }

        @Override
        public String typeName() { return "예금"; }

        @Override
        public String numberPrefix() { return "S"; }

        @Override
        public boolean requiresMonths() { return true; }

        @Override
        public Account create(String accountNumber, String ownerName, long amount, int months) {
            if (months <= 0) {
                throw new InvalidInputException("예금 가입 개월 수는 1 이상이어야 합니다.");
            }
            return new SavingsAccount(accountNumber, ownerName, amount, months);
        }
    }

    /** 적금 계좌 생성 규칙. 월 납입액과 납입 개월 수가 모두 1 이상이어야 한다. */
    class Installment implements AccountFactory {

        @Override
        public String typeCode() { return "3"; }

        @Override
        public String typeName() { return "적금"; }

        @Override
        public String numberPrefix() { return "I"; }

        @Override
        public String amountLabel() { return "월 납입액"; }

        @Override
        public boolean requiresMonths() { return true; }

        @Override
        public String monthsLabel() { return "납입 개월 수"; }

        @Override
        public Account create(String accountNumber, String ownerName, long amount, int months) {
            if (amount <= 0) {
                throw new InvalidInputException("월 납입액은 0원보다 커야 합니다.");
            }
            if (months <= 0) {
                throw new InvalidInputException("납입 개월 수는 1 이상이어야 합니다.");
            }
            return new InstallmentAccount(accountNumber, ownerName, amount, months);
        }
    }
}
