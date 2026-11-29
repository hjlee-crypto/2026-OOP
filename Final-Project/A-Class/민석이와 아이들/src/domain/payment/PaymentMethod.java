package domain.payment;

public interface PaymentMethod {
    boolean pay(int amount);
    boolean refund(int amount);

    // 기본적으로 구매 실적과 적립 대상이다. 포인트 결제만 재정의한다.
    default boolean earnsRewards() { return true; }

    // 고객에 묶인 결제 수단은 다른 고객이 사용할 수 없다.
    default boolean supportsCustomer(domain.customer.Customer customer) {
        return customer != null;
    }
}
