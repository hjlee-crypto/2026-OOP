package com.bank.exception;

/**
 * 존재하지 않는 계좌번호로 조회/거래를 시도한 경우.
 * "없는 계좌"는 사용자 입력 오류이므로 BankException 계층에 둔다.
 */
public class AccountNotFoundException extends BankException {

    private final String accountNumber;

    public AccountNotFoundException(String accountNumber) {
        super("존재하지 않는 계좌번호입니다: " + accountNumber);
        this.accountNumber = accountNumber;
    }

    public String getAccountNumber() { return accountNumber; }
}
