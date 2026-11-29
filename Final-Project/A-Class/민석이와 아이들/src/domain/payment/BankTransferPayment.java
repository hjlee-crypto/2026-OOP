package domain.payment;

public class BankTransferPayment implements PaymentMethod {
    private int balance;


    public BankTransferPayment(int balance) {
        if (balance < 0) throw new IllegalArgumentException("초기 금액은 음수일 수 없습니다.");
        this.balance = balance;
    }

    public int getBalance() { return balance; }

    @Override
    public boolean pay(int amount) {
        if (amount <= 0 || amount > balance) return false;
        balance -= amount;

        return true;
    }
}
