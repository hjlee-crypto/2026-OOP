package subway.domain.payment;

import subway.exception.PaymentException;
import subway.util.Money;

/** 충전식 간편결제 (잔액 부족 시 실패). 결제 수단이면서 충전도 된다. */
public class MobilePayment implements PaymentMethod, Rechargeable {

    private final String provider;
    private int balance;

    public MobilePayment(String provider, int balance) {
        this.provider = provider;
        this.balance = balance;
    }

    @Override
    public String getName() {
        return provider;
    }

    @Override
    public String getStatus() {
        return "잔액 " + Money.format(balance);
    }

    @Override
    public void pay(int amount) {
        if (amount > balance) {
            throw new PaymentException(provider + " 잔액이 부족합니다. (잔액 " + Money.format(balance) + ")");
        }
        balance -= amount;
    }

    @Override
    public void refund(int amount) {
        balance += amount;
    }

    @Override
    public void charge(int amount) {
        if (amount <= 0 || amount > MAX_CHARGE_AMOUNT) {
            throw new PaymentException("충전 금액은 1원 이상 " + Money.format(MAX_CHARGE_AMOUNT) + " 이하여야 합니다.");
        }
        balance += amount;
    }

    public int getBalance() {
        return balance;
    }
}
