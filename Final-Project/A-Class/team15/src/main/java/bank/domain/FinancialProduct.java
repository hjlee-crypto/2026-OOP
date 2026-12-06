package bank.domain;

import java.math.BigDecimal;

public abstract class FinancialProduct {
    public record Estimate(BigDecimal principal, BigDecimal interest) {
        public BigDecimal total() { return principal.add(interest); }
    }

    private final String name;
    private final BigDecimal rate;
    private final int months;

    protected FinancialProduct(String name, BigDecimal rate, int months) {
        this.name = name;
        this.rate = Money.rate(rate);
        if (months < 1 || months > 120) {
            throw new IllegalArgumentException("가입 기간은 1~120개월입니다.");
        }
        this.months = months;
    }

    @Override public final String toString() { return name; }
    public final BigDecimal rate() { return rate; }
    public final int months() { return months; }

    public final Estimate estimate(BigDecimal payment) {
        return calculate(Money.positive(payment));
    }

    protected abstract Estimate calculate(BigDecimal payment);
}
