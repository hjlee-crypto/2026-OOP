package subway.ui;

import subway.AppContext;
import subway.domain.discount.Coupon;
import subway.domain.payment.PaymentMethod;
import subway.domain.payment.Rechargeable;
import subway.domain.user.Customer;
import subway.domain.user.MembershipGrade;
import subway.exception.SubwayException;
import subway.util.Money;

import java.util.List;

/** 내 정보(등급·포인트·쿠폰·결제 수단)와 충전 화면 */
class MyInfoScreen implements Screen {

    private final Customer customer;
    private final ConsoleInput input;
    private final AppContext context;

    MyInfoScreen(Customer customer, AppContext context) {
        this.customer = customer;
        this.context = context;
        this.input = context.getInput();
    }

    @Override
    public String title() {
        return "내 정보/충전";
    }

    @Override
    public void show() {
        System.out.println("\n[내 정보]");
        System.out.println("이름: " + customer.getName() + " (" + customer.getRoleLabel() + ")");
        if (customer.isMember()) {
            MembershipGrade grade = customer.getGrade();
            System.out.println("등급: " + grade.getLabel() + " (적립률 " + grade.getEarnPercent() + "%)");
            System.out.println("포인트: " + customer.getPoints() + "P");
            System.out.println("누적 결제: " + Money.format(customer.getTotalSpent()));
            List<Coupon> coupons = customer.getUsableCoupons();
            System.out.println("보유 쿠폰: " + (coupons.isEmpty() ? "없음" : coupons.size() + "장"));
            coupons.forEach(c -> System.out.println("  - " + c.getName()));
        } else {
            System.out.println("※ 비회원은 포인트 적립과 쿠폰 혜택이 없습니다. 회원가입하면 10% 할인 쿠폰을 드려요.");
        }
        System.out.println("결제 수단:");
        customer.getPaymentMethods().forEach(m -> System.out.println("  - " + m.getName() + " (" + m.getStatus() + ")"));
        offerRecharge();
    }

    /** 충전 가능한 결제 수단(Rechargeable)만 골라 충전을 제안한다 */
    private void offerRecharge() {
        List<PaymentMethod> rechargeable = customer.getPaymentMethods().stream()
                .filter(m -> m instanceof Rechargeable)
                .toList();
        if (rechargeable.isEmpty() || !input.readYesNo("결제 수단을 충전하시겠습니까?")) {
            return;
        }
        PaymentMethod target = rechargeable.get(0);
        if (rechargeable.size() > 1) {
            for (int i = 0; i < rechargeable.size(); i++) {
                System.out.println((i + 1) + ". " + rechargeable.get(i).getName());
            }
            target = rechargeable.get(input.readInt("> ", 1, rechargeable.size()) - 1);
        }
        int amount = input.readInt("충전 금액 (1~" + Rechargeable.MAX_CHARGE_AMOUNT + "원) > ",
                1, Rechargeable.MAX_CHARGE_AMOUNT);
        try {
            ((Rechargeable) target).charge(amount);
            context.save();
            System.out.println("✔ 충전 완료: " + target.getName() + " (" + target.getStatus() + ")");
        } catch (SubwayException e) {
            System.out.println("✖ " + e.getMessage());
        }
    }
}
