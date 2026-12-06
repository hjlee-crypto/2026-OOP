package bank.domain;

import java.math.BigDecimal;

public final class InstallmentSavings extends FinancialProduct {
    public InstallmentSavings(BigDecimal rate, int months) {
        super("정기적금", rate, months);
    }

    @Override protected Estimate calculate(BigDecimal payment) {
        long months = months();
        // The first installment earns interest for the full term, and the last earns one month.
        long weightedMonths = months * (months + 1) / 2;
        return new Estimate(payment.multiply(BigDecimal.valueOf(months)),
                Money.interest(payment, rate(), weightedMonths));
    }
}
