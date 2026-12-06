package com.bank.exception;

/**
 * 금액 자체가 규칙에 맞지 않는 경우(0원 이하, 음수 최초 입금액 등).
 * 위반한 금액을 함께 보관해 메시지에 그대로 보여줄 수 있게 한다.
 */
public class InvalidAmountException extends BankException {

    private final long amount;

    public InvalidAmountException(String message) {
        this(message, 0L);
    }

    public InvalidAmountException(String message, long amount) {
        super(message);
        this.amount = amount;
    }

    public long getAmount() { return amount; }
}
