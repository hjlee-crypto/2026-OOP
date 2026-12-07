package subway.domain.user;

import subway.domain.discount.Coupon;
import subway.exception.PointException;

import java.util.List;

/**
 * 비회원 고객.
 * 포인트·쿠폰 필드를 물려받지 않고, Customer의 계약을 "혜택 없음"으로 지킨다.
 * - 등급은 NONE(적립률 0%)이라 적립 계산도 회원과 같은 방식으로 0이 나온다.
 * - canUsePoints()가 항상 false이므로 0보다 큰 usePoints()가 예외인 것은 회원과 같은 계약이다.
 * - 쿠폰 받기 기능은 애초에 없으므로(Member에만 있음) 거부할 일도 없다.
 */
public class Guest extends Customer {

    public Guest(int guestNumber) {
        super("guest-" + guestNumber, "비회원" + guestNumber);
    }

    @Override
    public boolean isMember() {
        return false;
    }

    @Override
    public MembershipGrade getGrade() {
        return MembershipGrade.NONE;
    }

    @Override
    public int getPoints() {
        return 0;
    }

    @Override
    public int getTotalSpent() {
        return 0;
    }

    @Override
    public boolean canUsePoints() {
        return false;
    }

    @Override
    public void usePoints(int amount) {
        if (amount < 0) {
            throw new PointException("사용 포인트는 음수일 수 없습니다.");
        }
        if (amount > 0) {
            throw new PointException("비회원은 포인트를 사용할 수 없습니다.");
        }
    }

    @Override
    public void refundPoints(int amount) {
        if (amount != 0) {
            // 비회원은 포인트를 쓸 수 없으므로 되돌릴 포인트도 0뿐이다. 0이 아니면 호출한 쪽의 오류
            throw new IllegalStateException("비회원에게는 되돌릴 포인트가 없습니다.");
        }
    }

    @Override
    public int earnPoints(int paidAmount) {
        return getGrade().calculatePoints(paidAmount); // NONE 등급: 0
    }

    @Override
    public List<Coupon> getUsableCoupons() {
        return List.of();
    }

    @Override
    public boolean ownsCoupon(Coupon coupon) {
        return false;
    }

    @Override
    public String getRoleLabel() {
        return "비회원";
    }
}
