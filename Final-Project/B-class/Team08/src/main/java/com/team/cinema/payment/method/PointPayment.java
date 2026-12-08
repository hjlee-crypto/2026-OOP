package com.team.cinema.payment.method;

/** 포인트 결제. 승인하면 잔액이 줄고, 환불하면 돌려준다. */
public class PointPayment extends ValidatedPaymentMethod {
    private final PointWallet wallet;

    public PointPayment(PointWallet wallet) { this.wallet = wallet; }

    @Override protected void approve(int amount) { wallet.use(amount); }
    @Override public void refund(int amount) { wallet.restore(amount); }
    @Override public String getName() { return "포인트"; }
}
