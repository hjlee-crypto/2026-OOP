package bank.domain;

import java.math.BigDecimal;
import java.util.Objects;

public final class Account {
    private final String number;
    private final String owner;
    private final BigDecimal balance;

    public Account(String number, String owner, BigDecimal balance) {
        this.number = Objects.requireNonNull(number);
        this.owner = Objects.requireNonNull(owner);
        this.balance = Money.nonNegative(balance);
    }

    public String number() { return number; }
    public String owner() { return owner; }
    public BigDecimal balance() { return balance; }

    public Account deposit(BigDecimal amount) {
        return new Account(number, owner, balance.add(Money.positive(amount)));
    }

    public Account withdraw(BigDecimal amount) {
        BigDecimal remaining = balance.subtract(Money.positive(amount));
        if (remaining.signum() < 0) {
            throw new IllegalArgumentException("잔액이 부족합니다. 현재 잔액 " + balance.toPlainString() + "원");
        }
        return new Account(number, owner, remaining);
    }
}
