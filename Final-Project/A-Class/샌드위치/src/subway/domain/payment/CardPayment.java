package subway.domain.payment;

import subway.exception.PaymentException;
import subway.util.Money;

/** 신용카드 결제 (한도 초과 시 실패) */
public class CardPayment implements PaymentMethod {

    private final String maskedNumber;
    private int remainingLimit;

    public CardPayment(String lastFourDigits, int limit) {
        this.maskedNumber = "****-****-****-" + lastFourDigits;
        this.remainingLimit = limit;
    }

    @Override
    public String getName() {
        return "신용카드(" + maskedNumber + ")";
    }

    @Override
    public String getStatus() {
        return "남은 한도 " + Money.format(remainingLimit);
    }

    @Override
    public void pay(int amount) {
        if (amount > remainingLimit) {
            throw new PaymentException("카드 한도가 부족합니다. (남은 한도 " + Money.format(remainingLimit) + ")");
        }
        remainingLimit -= amount;
    }

    @Override
    public void refund(int amount) {
        remainingLimit += amount;
    }
}
