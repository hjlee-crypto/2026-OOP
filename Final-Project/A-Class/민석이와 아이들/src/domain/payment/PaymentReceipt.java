package domain.payment;

import domain.customer.Customer;

public class PaymentReceipt {
    private final Customer customer;
    private final PaymentMethod paymentMethod;
    private final int amount;
    private final int earnedPoints;
    private final int purchaseAmount;
    private boolean refunded;

    PaymentReceipt(Customer customer, PaymentMethod paymentMethod, int amount,
                   int earnedPoints, int purchaseAmount) {
        this.customer = customer;
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.earnedPoints = earnedPoints;
        this.purchaseAmount = purchaseAmount;
    }

    public Customer getCustomer() { return customer; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public int getAmount() { return amount; }
    public int getEarnedPoints() { return earnedPoints; }
    public int getPurchaseAmount() { return purchaseAmount; }
    public boolean isRefunded() { return refunded; }
    void markRefunded() { refunded = true; }
}
