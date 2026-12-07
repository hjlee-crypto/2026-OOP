package subway.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import subway.Fixtures;
import subway.domain.discount.Coupon;
import subway.domain.discount.FixedAmountCoupon;
import subway.domain.menu.Sandwich;
import subway.domain.menu.ingredient.IngredientType;
import subway.domain.order.Cart;
import subway.domain.order.DiningOption;
import subway.domain.order.Order;
import subway.domain.payment.MobilePayment;
import subway.domain.payment.PaymentMethod;
import subway.domain.user.Customer;
import subway.domain.user.Guest;
import subway.domain.user.Member;
import subway.exception.CouponException;
import subway.exception.InvalidOrderStateException;
import subway.exception.OrderException;
import subway.exception.PaymentException;
import subway.repository.MemoryOrderRepository;
import subway.repository.MemoryUserRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderServiceTest {

    private OrderService orderService;
    private Member customer;
    private Coupon coupon3000;
    private PaymentMethod card;
    private MobilePayment subwayPay;
    private Cart cart;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(new MemoryOrderRepository());
        customer = new Member("lee", "이샌드", 5_000);
        coupon3000 = new Coupon(new FixedAmountCoupon("3,000원", 3_000, 10_000));
        customer.issueCoupon(coupon3000);
        MemberService.giveDefaultPaymentMethods(customer); // 카드 30만 원 한도, 서브웨이페이 잔액 1만 원
        card = customer.getPaymentMethods().get(0);
        subwayPay = (MobilePayment) customer.getPaymentMethods().get(1);

        cart = new Cart();
        Sandwich sandwich = Fixtures.bmtWithBread(); // 7,500원
        sandwich.addIngredient(Fixtures.ingredient(IngredientType.TOPPING, "베이컨")); // +1,600
        cart.add(sandwich);
        cart.add(Fixtures.drink("코카콜라 355ml")); // +2,200 → 합계 11,300원
    }

    @Test
    @DisplayName("쿠폰과 포인트를 쓰면 할인 후 금액만 결제되고 쿠폰은 사용 처리된다")
    void placeOrderWithCouponAndPoints() {
        Order order = orderService.placeOrder(customer, cart, DiningOption.DINE_IN, coupon3000, 1_000, card);

        assertEquals(11_300, order.getTotalPrice());
        assertEquals(3_000, order.getDiscountAmount());
        assertEquals(7_300, order.getPaidAmount());
        assertEquals(4_000, customer.getPoints());
        assertTrue(coupon3000.isUsed());
        assertTrue(cart.isEmpty());
        assertEquals("접수", order.getStateName());
    }

    @Test
    @DisplayName("결제가 실패하면 포인트는 돌아오고 쿠폰은 사용되지 않으며 장바구니가 유지된다")
    void paymentFailureRollsBack() {
        cart.add(Fixtures.drink("스프라이트 355ml")); // 13,500원 → 할인·포인트 후 9,500원, 서브웨이페이 잔액은 10,000원
        cart.add(Fixtures.drink("코카콜라 355ml")); // 15,700원 → 할인·포인트 후 11,700원 > 잔액

        assertThrows(PaymentException.class,
                () -> orderService.placeOrder(customer, cart, DiningOption.TAKE_OUT, coupon3000, 1_000, subwayPay));

        assertEquals(5_000, customer.getPoints());
        assertFalse(coupon3000.isUsed());
        assertEquals(10_000, subwayPay.getBalance());
        assertFalse(cart.isEmpty());
    }

    @Test
    @DisplayName("취소하면 결제 금액·포인트·쿠폰이 모두 돌아온다")
    void cancelRefundsEverything() {
        Order order = orderService.placeOrder(customer, cart, DiningOption.DINE_IN, coupon3000, 1_000, subwayPay);
        assertEquals(10_000 - 7_300, subwayPay.getBalance());

        orderService.cancel(order, customer);

        assertEquals("취소", order.getStateName());
        assertEquals(10_000, subwayPay.getBalance());
        assertEquals(5_000, customer.getPoints());
        assertFalse(coupon3000.isUsed());
    }

    @Test
    @DisplayName("제조가 시작된 주문은 취소할 수 없고 환불도 일어나지 않는다")
    void cannotCancelAfterPreparing() {
        Order order = orderService.placeOrder(customer, cart, DiningOption.DINE_IN, coupon3000, 1_000, card);
        orderService.startPreparing(order);

        assertThrows(InvalidOrderStateException.class, () -> orderService.cancel(order, customer));
        assertEquals("제조 중", order.getStateName());
        assertEquals(4_000, customer.getPoints()); // 포인트 환불 없음
        assertTrue(coupon3000.isUsed());           // 쿠폰 복구 없음
    }

    @Test
    @DisplayName("완료 처리하면 결제 금액에 대해 포인트가 적립된다")
    void completeEarnsPoints() {
        Order order = orderService.placeOrder(customer, cart, DiningOption.DINE_IN, null, 0, card);
        orderService.startPreparing(order);
        int earned = orderService.complete(order);

        assertEquals(113, earned); // 11,300원의 1%
        assertEquals(5_113, customer.getPoints());
    }

    @Test
    @DisplayName("다른 고객의 쿠폰이나 결제 수단은 사용할 수 없다")
    void cannotUseOthersCouponOrPayment() {
        Customer other = new Member("kim", "김서브", 0);
        MemberService.giveDefaultPaymentMethods(other);

        assertThrows(CouponException.class,
                () -> orderService.placeOrder(other, cart, DiningOption.DINE_IN, coupon3000, 0,
                        other.getPaymentMethods().get(0)));
        assertThrows(PaymentException.class,
                () -> orderService.placeOrder(other, cart, DiningOption.DINE_IN, null, 0, card));
    }

    @Test
    @DisplayName("다른 고객의 주문은 취소할 수 없다")
    void cannotCancelOthersOrder() {
        Order order = orderService.placeOrder(customer, cart, DiningOption.DINE_IN, null, 0, card);
        assertThrows(OrderException.class, () -> orderService.cancel(order, new Member("kim", "김서브", 0)));
    }

    @Test
    @DisplayName("빈 장바구니는 주문할 수 없다")
    void emptyCart() {
        assertThrows(OrderException.class,
                () -> orderService.placeOrder(customer, new Cart(), DiningOption.DINE_IN, null, 0, card));
    }

    @Test
    @DisplayName("비회원 주문은 완료해도 적립되지 않는다")
    void guestEarnsNothing() {
        Guest guest = new MemberService(new MemoryUserRepository()).createGuest();
        Order order = orderService.placeOrder(guest, cart, DiningOption.TAKE_OUT, null, 0,
                guest.getPaymentMethods().get(0));
        orderService.startPreparing(order);
        assertEquals(0, orderService.complete(order));
    }
}
