package bank.domain;

import java.math.BigDecimal;

public final class Deposit extends FinancialProduct {
    public Deposit(BigDecimal rate, int months) {
        super("정기예금", rate, months);
    }

    @Override protected Estimate calculate(BigDecimal payment) {
        return new Estimate(payment, Money.interest(payment, rate(), months()));
    }
}
