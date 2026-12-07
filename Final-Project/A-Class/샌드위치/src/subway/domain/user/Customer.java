package subway.domain.user;

import subway.domain.discount.Coupon;
import subway.domain.payment.PaymentMethod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 고객(회원·비회원)의 공통 부모 (추상 클래스).
 * 주문 서비스가 고객에게 기대하는 "계약"을 정하고, 회원(Member)과 비회원(Guest)이 각자의 방식으로 지킨다.
 *
 * [SOLID - L 개선] 개선 전에는 비회원이 회원 클래스를 상속하면서 쿠폰 받기를 예외로 거부했다.
 * 부모 타입으로 쓰던 코드가 비회원을 받으면 깨지는 구조(리스코프 치환 원칙 위반)였다.
 * 지금은 회원에게만 있는 기능(쿠폰 받기)은 Member에만 두고, 여기에는 두 고객 모두 지킬 수 있는 계약만 둔다.
 */
public abstract class Customer extends User {

    private final List<PaymentMethod> paymentMethods = new ArrayList<>();

    protected Customer(String id, String name) {
        super(id, name);
    }

    // ---- 회원 혜택: 하위 클래스가 계약을 지키며 구현 ----

    public abstract boolean isMember();

    public abstract MembershipGrade getGrade();

    public abstract int getPoints();

    public abstract int getTotalSpent();

    /** 지금 포인트를 쓸 수 있는가. false이면 0보다 큰 usePoints()는 PointException */
    public abstract boolean canUsePoints();

    /**
     * 포인트 사용. 0은 언제나 허용된다.
     * 음수이거나, canUsePoints()가 false인데 0보다 크거나, 보유량보다 많으면 PointException.
     */
    public abstract void usePoints(int amount);

    /** usePoints()로 실제 사용했던 포인트를 되돌린다 (결제 실패·주문 취소) */
    public abstract void refundPoints(int amount);

    /** 결제 금액에 등급 적립률을 적용해 적립하고, 적립된 포인트(0 이상)를 돌려준다 */
    public abstract int earnPoints(int paidAmount);

    /** 아직 사용하지 않은 쿠폰. 없으면 빈 목록 */
    public abstract List<Coupon> getUsableCoupons();

    public abstract boolean ownsCoupon(Coupon coupon);

    // ---- 결제 수단: 회원·비회원 공통 ----

    public void addPaymentMethod(PaymentMethod method) {
        paymentMethods.add(method);
    }

    public List<PaymentMethod> getPaymentMethods() {
        return Collections.unmodifiableList(paymentMethods);
    }

    public boolean ownsPaymentMethod(PaymentMethod method) {
        return paymentMethods.contains(method);
    }

    /** 회원과 비회원 모두 고객으로 방문한다 */
    @Override
    public <R> R accept(UserVisitor<R> visitor) {
        return visitor.visitCustomer(this);
    }
}
