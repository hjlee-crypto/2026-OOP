package subway.ui;

import subway.AppContext;
import subway.domain.discount.Coupon;
import subway.domain.order.Cart;
import subway.domain.order.DiningOption;
import subway.domain.order.Order;
import subway.domain.payment.PaymentMethod;
import subway.domain.user.Customer;
import subway.domain.user.Member;
import subway.exception.SubwayException;
import subway.service.OrderService;
import subway.util.Money;

import java.util.List;

/** 결제 화면: 식사 방법 → 쿠폰 → 포인트 → 결제 수단 → 주문 접수·영수증. 금액 계산과 규칙 검사는 OrderService가 한다. */
class CheckoutScreen implements Screen {

    private final Customer customer;
    private final Cart cart;
    private final ConsoleInput input;
    private final OrderService orderService;
    private final AppContext context;

    CheckoutScreen(Customer customer, Cart cart, AppContext context) {
        this.customer = customer;
        this.cart = cart;
        this.context = context;
        this.input = context.getInput();
        this.orderService = context.getOrderService();
    }

    @Override
    public String title() {
        return "결제하기";
    }

    @Override
    public void show() {
        if (cart.isEmpty()) {
            System.out.println("장바구니가 비어 있습니다.");
            return;
        }
        CartScreen.print(cart);
        DiningOption diningOption = chooseDiningOption();
        int total = cart.getTotalPrice();

        Coupon coupon = chooseCoupon(total);
        int discount = coupon == null ? 0 : coupon.getPolicy().calculateDiscount(total);
        int afterDiscount = total - discount;
        System.out.println("할인 후 금액: " + Money.format(afterDiscount));

        int points = choosePoints(afterDiscount);
        PaymentMethod payment = choosePayment();
        try {
            Order order = orderService.placeOrder(customer, cart, diningOption, coupon, points, payment);
            context.save();
            System.out.println("\n✔ 주문이 접수되었습니다!");
            ReceiptPrinter.print(order);
        } catch (SubwayException e) {
            System.out.println("✖ 결제 실패: " + e.getMessage());
            System.out.println("  장바구니는 그대로 유지됩니다.");
        }
    }

    private DiningOption chooseDiningOption() {
        DiningOption[] options = DiningOption.values();
        System.out.println("\n[식사 방법]");
        for (int i = 0; i < options.length; i++) {
            System.out.println((i + 1) + ". " + options[i].getLabel());
        }
        return options[input.readInt("> ", 1, options.length) - 1];
    }

    /** 내가 가진 쿠폰 중 하나를 고른다. 사용하지 않으면 null. */
    private Coupon chooseCoupon(int total) {
        List<Coupon> coupons = customer.getUsableCoupons();
        if (coupons.isEmpty()) {
            System.out.println("\n※ 사용할 수 있는 쿠폰이 없습니다.");
            return null;
        }
        System.out.println("\n[내 쿠폰]");
        System.out.println("0. 사용 안 함");
        for (int i = 0; i < coupons.size(); i++) {
            Coupon c = coupons.get(i);
            String note = c.isApplicable(total)
                    ? " → -" + Money.format(c.getPolicy().calculateDiscount(total))
                    : " (조건 미충족)";
            System.out.println((i + 1) + ". " + c.getName() + note);
        }
        int choice = input.readInt("> ", 0, coupons.size());
        if (choice == 0) {
            return null;
        }
        Coupon chosen = coupons.get(choice - 1);
        if (!chosen.isApplicable(total)) {
            System.out.println("  ! 쿠폰 사용 조건을 충족하지 않아 쿠폰 없이 진행합니다.");
            return null;
        }
        return chosen;
    }

    private int choosePoints(int afterDiscount) {
        if (customer.canUsePoints()) {
            int max = Math.min(customer.getPoints(), afterDiscount);
            return input.readInt("사용할 포인트 (보유 " + customer.getPoints() + "P, 0~" + max + ") > ", 0, max);
        }
        if (customer.isMember()) {
            System.out.println("※ 포인트는 " + Member.MIN_USABLE_POINTS + "P 이상부터 사용 가능합니다. (보유 "
                    + customer.getPoints() + "P)");
        }
        return 0;
    }

    /** 내 결제 수단 중 하나를 고른다. 잔액·한도는 주문이 끝나도 유지된다. */
    private PaymentMethod choosePayment() {
        List<PaymentMethod> methods = customer.getPaymentMethods();
        System.out.println("\n[결제 수단]");
        for (int i = 0; i < methods.size(); i++) {
            PaymentMethod m = methods.get(i);
            System.out.println((i + 1) + ". " + m.getName() + " (" + m.getStatus() + ")");
        }
        return methods.get(input.readInt("> ", 1, methods.size()) - 1);
    }
}
