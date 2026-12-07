package subway.domain.user;

import subway.domain.discount.Coupon;
import subway.exception.PointException;

import java.util.ArrayList;
import java.util.List;

/**
 * 회원 고객. 포인트·등급·쿠폰을 가진다.
 * 포인트와 누적 결제 금액은 private이며, 규칙이 담긴 메소드로만 바뀐다 (은닉성).
 * 예: setPoints() 같은 메소드는 일부러 만들지 않았다.
 */
public class Member extends Customer {

    public static final int MIN_USABLE_POINTS = 1_000;

    private int points;
    private int totalSpent;
    private MembershipGrade grade = MembershipGrade.BRONZE;
    private final List<Coupon> coupons = new ArrayList<>();

    public Member(String id, String name, int initialPoints) {
        super(id, name);
        if (initialPoints < 0) {
            throw new IllegalArgumentException("초기 포인트는 음수일 수 없습니다.");
        }
        this.points = initialPoints;
    }

    @Override
    public boolean isMember() {
        return true;
    }

    @Override
    public boolean canUsePoints() {
        return points >= MIN_USABLE_POINTS;
    }

    @Override
    public void usePoints(int amount) {
        if (amount < 0) {
            throw new PointException("사용 포인트는 음수일 수 없습니다.");
        }
        if (amount == 0) {
            return;
        }
        if (!canUsePoints()) {
            throw new PointException("포인트는 " + MIN_USABLE_POINTS + "P 이상 보유 시 사용할 수 있습니다.");
        }
        if (amount > points) {
            throw new PointException("보유 포인트(" + points + "P)보다 많이 사용할 수 없습니다.");
        }
        points -= amount;
    }

    @Override
    public void refundPoints(int amount) {
        if (amount < 0) {
            throw new PointException("환불 포인트는 음수일 수 없습니다.");
        }
        points += amount;
    }

    /** 주문 완료 시 적립하고, 누적 결제 금액으로 등급을 다시 계산한다 */
    @Override
    public int earnPoints(int paidAmount) {
        int earned = grade.calculatePoints(paidAmount);
        points += earned;
        totalSpent += paidAmount;
        grade = MembershipGrade.of(totalSpent);
        return earned;
    }

    /** 쿠폰 지급은 회원에게만 있는 기능이다 */
    public void issueCoupon(Coupon coupon) {
        coupons.add(coupon);
    }

    @Override
    public List<Coupon> getUsableCoupons() {
        return coupons.stream().filter(c -> !c.isUsed()).toList();
    }

    @Override
    public boolean ownsCoupon(Coupon coupon) {
        return coupons.contains(coupon);
    }

    @Override
    public int getPoints() {
        return points;
    }

    @Override
    public int getTotalSpent() {
        return totalSpent;
    }

    @Override
    public MembershipGrade getGrade() {
        return grade;
    }

    @Override
    public String getRoleLabel() {
        return "고객";
    }
}
