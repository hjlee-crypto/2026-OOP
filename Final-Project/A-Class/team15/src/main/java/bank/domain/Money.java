package bank.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money {
    private Money() {}

    public static BigDecimal won(BigDecimal value) {
        try {
            return value.setScale(0, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("금액은 원 단위 정수로 입력하세요.");
        }
    }

    public static BigDecimal nonNegative(BigDecimal value) {
        BigDecimal amount = won(value);
        if (amount.signum() < 0) throw new IllegalArgumentException("금액은 0원 이상이어야 합니다.");
        return amount;
    }

    public static BigDecimal positive(BigDecimal value) {
        BigDecimal amount = won(value);
        if (amount.signum() <= 0) throw new IllegalArgumentException("금액은 0원보다 커야 합니다.");
        return amount;
    }

    public static BigDecimal rate(BigDecimal value) {
        if (value.signum() < 0 || value.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("연이율은 0%에서 100% 사이로 입력하세요.");
        }
        return value.stripTrailingZeros();
    }

    public static BigDecimal interest(BigDecimal amount, BigDecimal rate, long months) {
        return amount.multiply(rate).multiply(BigDecimal.valueOf(months))
                .divide(BigDecimal.valueOf(1200), 0, RoundingMode.HALF_UP);
    }
}
