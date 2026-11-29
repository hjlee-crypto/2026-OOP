package domain.payment;

import domain.customer.Customer;

public class PaymentService {
    // 실패 시 null. 금액과 적립 가능 여부를 먼저 검사한다.
    public PaymentReceipt pay(Customer customer, PaymentMethod method, int amount) {
        if (customer == null || method == null || amount <= 0) return null;
        if (!method.supportsCustomer(customer)) return null;

        int earnedPoints = 0;
        int purchaseAmount = 0;
        if (method.earnsRewards()) {
            earnedPoints = (int) ((long) amount * customer.getGrade().getRewardRate() / 100);
            purchaseAmount = amount;
        }
        if (earnedPoints > Integer.MAX_VALUE - customer.getPoints()) return null;
        if (purchaseAmount > Long.MAX_VALUE - customer.getTotalPurchaseAmount()) return null;
        if (!method.pay(amount)) return null;

        if (earnedPoints > 0) customer.addPoints(earnedPoints);
        if (purchaseAmount > 0) customer.addPurchaseAmount(purchaseAmount);
        return new PaymentReceipt(customer, method, amount, earnedPoints, purchaseAmount);
    }

    // 전체 환불만 지원한다. 원래 결제 당시의 적립액과 실적을 회수한다.
    public boolean refund(PaymentReceipt receipt) {
        if (receipt == null || receipt.isRefunded()) return false;
        Customer customer = receipt.getCustomer();
        int earned = receipt.getEarnedPoints();
        int purchase = receipt.getPurchaseAmount();
        if (customer.getPoints() < earned || customer.getTotalPurchaseAmount() < purchase) return false;
        if (!receipt.getPaymentMethod().refund(receipt.getAmount())) return false;

        if (earned > 0) customer.usePoints(earned);
        if (purchase > 0) customer.removePurchaseAmount(purchase);
        receipt.markRefunded();
        return true;
    }
}
