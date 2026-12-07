package subway.service;

import subway.domain.discount.Coupon;
import subway.domain.discount.DiscountPolicy;
import subway.domain.discount.NoDiscount;
import subway.domain.order.Cart;
import subway.domain.order.DiningOption;
import subway.domain.order.Order;
import subway.domain.payment.PaymentMethod;
import subway.domain.user.Customer;
import subway.exception.CouponException;
import subway.exception.OrderException;
import subway.exception.PaymentException;
import subway.exception.PointException;
import subway.repository.OrderRepository;

import java.util.List;
import java.util.Optional;

/**
 * 주문 흐름을 조율하는 서비스.
 * 직접 계산하지 않고 장바구니·할인 정책·고객·결제 수단·주문 객체에게 일을 맡긴다 (객체 간 협력).
 */
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * 주문 접수. 쿠폰을 쓰지 않으면 coupon에 null을 넘긴다.
     * 결제가 실패하면 사용한 포인트를 되돌리고, 쿠폰은 사용 처리하지 않는다.
     */
    public Order placeOrder(Customer customer, Cart cart, DiningOption diningOption, Coupon coupon,
                            int pointsToUse, PaymentMethod paymentMethod) {
        if (cart.isEmpty()) {
            throw new OrderException("장바구니가 비어 있습니다.");
        }
        if (!customer.ownsPaymentMethod(paymentMethod)) {
            throw new PaymentException("본인의 결제 수단만 사용할 수 있습니다.");
        }
        int total = cart.getTotalPrice();
        DiscountPolicy discount = resolveDiscount(customer, coupon, total);
        int discountAmount = discount.calculateDiscount(total);
        int afterDiscount = total - discountAmount;
        if (pointsToUse > afterDiscount) {
            throw new PointException("결제 금액보다 많은 포인트는 사용할 수 없습니다.");
        }

        customer.usePoints(pointsToUse);
        int payAmount = afterDiscount - pointsToUse;
        try {
            paymentMethod.pay(payAmount);
        } catch (PaymentException e) {
            customer.refundPoints(pointsToUse); // 결제 실패 시 포인트 원상 복구
            throw e;
        }
        if (coupon != null) {
            coupon.use(); // 결제가 성공한 뒤에만 쿠폰을 사용 처리
        }

        Order order = new Order(orderRepository.nextId(), customer, cart.getItems(), total,
                discount, discountAmount, pointsToUse, payAmount, paymentMethod, diningOption, coupon);
        orderRepository.save(order);
        cart.clear();
        return order;
    }

    /** 쿠폰 검사 후 적용할 할인 정책을 고른다. 쿠폰이 없으면 할인 없음. */
    private DiscountPolicy resolveDiscount(Customer customer, Coupon coupon, int total) {
        if (coupon == null) {
            return new NoDiscount();
        }
        if (!customer.ownsCoupon(coupon)) {
            throw new CouponException("본인의 쿠폰만 사용할 수 있습니다.");
        }
        if (coupon.isUsed()) {
            throw new CouponException("이미 사용한 쿠폰입니다: " + coupon.getName());
        }
        if (!coupon.isApplicable(total)) {
            throw new CouponException("쿠폰 사용 조건을 충족하지 않습니다: " + coupon.getName());
        }
        return coupon.getPolicy();
    }

    /** 고객 취소: 본인 주문만, 접수 상태에서만 (상태 판단은 Order의 상태 객체가 함) */
    public void cancel(Order order, Customer requester) {
        if (!order.isOwnedBy(requester)) {
            throw new OrderException("본인의 주문만 취소할 수 있습니다.");
        }
        order.cancel();
        order.getPaymentMethod().refund(order.getPaidAmount());
        order.getCustomer().refundPoints(order.getUsedPoints());
        order.getCoupon().ifPresent(Coupon::restore);
    }

    public void startPreparing(Order order) {
        order.startPreparing();
    }

    /** 완료 처리 후 고객에게 포인트 적립. 적립된 포인트를 돌려준다. */
    public int complete(Order order) {
        order.complete();
        return order.getCustomer().earnPoints(order.getPaidAmount());
    }

    public Optional<Order> findById(int id) {
        return orderRepository.findById(id);
    }

    public List<Order> findOrdersOf(Customer customer) {
        return orderRepository.findByCustomer(customer);
    }

    public List<Order> findActiveOrders() {
        return orderRepository.findActive();
    }

    public List<Order> findAllOrders() {
        return orderRepository.findAll();
    }
}
