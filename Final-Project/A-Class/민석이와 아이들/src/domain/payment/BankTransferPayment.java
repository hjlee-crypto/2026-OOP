package domain.payment;

public class BankTransferPayment implements PaymentMethod {
    private int balance;
    private int paidAmount; // 아직 복원하지 않은 결제 금액의 합계

    public BankTransferPayment(int balance) {
        if (balance < 0) throw new IllegalArgumentException("초기 금액은 음수일 수 없습니다.");
        this.balance = balance;
    }

    public int getBalance() { return balance; }

    @Override
    public boolean pay(int amount) {
        if (amount <= 0 || amount > balance) return false;
        balance -= amount;
        paidAmount += amount;
        return true;
    }

    @Override
    public boolean refund(int amount) {
        if (amount <= 0 || amount > paidAmount) return false;
        balance += amount;
        paidAmount -= amount;
        return true;
    }
}
