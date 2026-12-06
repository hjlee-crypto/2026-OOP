package com.bank.exception;

/**
 * 잔액 부족. 출금 시 잔액보다 큰 금액을 요청한 경우.
 * 계산에 쓰인 값(계좌번호/요청액/잔액)을 보관해 화면에서 상세 안내에 사용할 수 있게 한다.
 */
public class InsufficientBalanceException extends BankException {

    private final String accountNumber;
    private final long requested;
    private final long balance;

    public InsufficientBalanceException(String accountNumber, long requested, long balance) {
        super(String.format("잔액이 부족합니다. (계좌 %s / 요청 %,d원 / 잔액 %,d원)",
                accountNumber, requested, balance));
        this.accountNumber = accountNumber;
        this.requested = requested;
        this.balance = balance;
    }

    public String getAccountNumber() { return accountNumber; }
    public long getRequested() { return requested; }
    public long getBalance() { return balance; }
}
