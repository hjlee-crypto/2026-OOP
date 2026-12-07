package subway.domain.order;

import subway.domain.discount.Coupon;
import subway.domain.discount.DiscountPolicy;
import subway.domain.menu.MenuItem;
import subway.domain.order.state.OrderState;
import subway.domain.order.state.ReceivedState;
import subway.domain.payment.PaymentMethod;
import subway.domain.user.Customer;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 결제가 끝난 주문 한 건.
 * 금액 정보는 생성 시점에 확정되어 바뀌지 않고(final),
 * 상태만 상태 객체에게 위임해 바뀐다.
 */
public class Order implements Serializable {

    private final int id;
    private final Customer customer;
    private final List<MenuItem> items;
    private final int totalPrice;
    private final DiscountPolicy discountPolicy;
    private final int discountAmount;
    private final int usedPoints;
    private final int paidAmount;
    private final PaymentMethod paymentMethod;
    private final DiningOption diningOption;
    private final Coupon coupon; // 쿠폰을 쓰지 않았으면 null
    private final LocalDateTime orderedAt;
    private OrderState state;

    public Order(int id, Customer customer, List<MenuItem> items, int totalPrice,
                 DiscountPolicy discountPolicy, int discountAmount, int usedPoints,
                 int paidAmount, PaymentMethod paymentMethod, DiningOption diningOption, Coupon coupon) {
        this.id = id;
        this.customer = customer;
        this.items = List.copyOf(items);
        this.totalPrice = totalPrice;
        this.discountPolicy = discountPolicy;
        this.discountAmount = discountAmount;
        this.usedPoints = usedPoints;
        this.paidAmount = paidAmount;
        this.paymentMethod = paymentMethod;
        this.diningOption = diningOption;
        this.coupon = coupon;
        this.orderedAt = LocalDateTime.now();
        this.state = new ReceivedState();
    }

    // ---- 상태 변경: 판단은 상태 객체가 한다 ----
    public void startPreparing() {
        state = state.startPreparing();
    }

    public void complete() {
        state = state.complete();
    }

    public void cancel() {
        state = state.cancel();
    }

    public boolean isOwnedBy(Customer other) {
        return customer == other;
    }

    public boolean isFinished() {
        return state.isFinished();
    }

    public String getItemSummary() {
        return items.stream().map(MenuItem::getName).collect(Collectors.joining(", "));
    }

    public int getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<MenuItem> getItems() {
        return items;
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public DiscountPolicy getDiscountPolicy() {
        return discountPolicy;
    }

    public int getDiscountAmount() {
        return discountAmount;
    }

    public int getUsedPoints() {
        return usedPoints;
    }

    public int getPaidAmount() {
        return paidAmount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public Optional<Coupon> getCoupon() {
        return Optional.ofNullable(coupon);
    }

    public DiningOption getDiningOption() {
        return diningOption;
    }

    public LocalDateTime getOrderedAt() {
        return orderedAt;
    }

    public String getStateName() {
        return state.getName();
    }
}
