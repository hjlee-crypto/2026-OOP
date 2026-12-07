package subway.domain.payment;

/**
 * 충전할 수 있는 결제 수단 (서브웨이페이 등).
 * 모든 결제 수단이 충전 기능을 갖는 것은 아니므로 PaymentMethod와 따로 분리했다 (인터페이스 분리 원칙).
 */
public interface Rechargeable {

    int MAX_CHARGE_AMOUNT = 100_000;

    void charge(int amount);
}
