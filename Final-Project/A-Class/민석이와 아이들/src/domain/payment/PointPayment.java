package domain.payment;

import domain.customer.Customer;

public class PointPayment implements PaymentMethod {
    private final Customer customer;
    private long paidAmount;

    public PointPayment(Customer customer) {
        if (customer == null) throw new IllegalArgumentException("고객이 없습니다.");
        this.customer = customer;
    }

    public Customer getCustomer() { return customer; }

    @Override
    public boolean supportsCustomer(Customer customer) { return this.customer == customer; }

    @Override
    public boolean earnsRewards() { return false; }

    @Override
    public boolean pay(int amount) {
        if (amount <= 0 || amount > Long.MAX_VALUE - paidAmount) return false;
        if (!customer.usePoints(amount)) return false;
        paidAmount += amount;
        return true;
    }

    @Override
    public boolean refund(int amount) {
        if (amount <= 0 || amount > paidAmount) return false;
        if (!customer.addPoints(amount)) return false;
        paidAmount -= amount;
        return true;
    }
}
