package domain.payment;

public class CardPayment implements PaymentMethod {
    private int availableLimit;


    public CardPayment(int availableLimit) {
        if (availableLimit < 0) throw new IllegalArgumentException("초기 금액은 음수일 수 없습니다.");
        this.availableLimit = availableLimit;
    }

    public int getAvailableLimit() { return availableLimit; }

    @Override
    public boolean pay(int amount) {
        if (amount <= 0 || amount > availableLimit) return false;
        availableLimit -= amount;

        return true;
    }
}
