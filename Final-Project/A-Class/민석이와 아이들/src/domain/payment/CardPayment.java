package domain.payment;

public class CardPayment implements PaymentMethod {
    private int availableLimit;
    private int paidAmount; // 아직 복원하지 않은 결제 금액의 합계

    public CardPayment(int availableLimit) {
        if (availableLimit < 0) throw new IllegalArgumentException("초기 금액은 음수일 수 없습니다.");
        this.availableLimit = availableLimit;
    }

    public int getAvailableLimit() { return availableLimit; }

    @Override
    public boolean pay(int amount) {
        if (amount <= 0 || amount > availableLimit) return false;
        availableLimit -= amount;
        paidAmount += amount;
        return true;
    }

    @Override
    public boolean refund(int amount) {
        if (amount <= 0 || amount > paidAmount) return false;
        availableLimit += amount;
        paidAmount -= amount;
        return true;
    }
}
