import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class Order {
    private final int id;
    private final Account member;
    private final List<OrderItem> items;
    private final long total, discount, paid, points;
    private final MembershipGrade grade;
    private LocalDateTime confirmedAt;
    private boolean cancelled;

    public Order(int id, Account member, List<OrderItem> items) {
        if (items.isEmpty()) throw new IllegalArgumentException("구매할 상품이 없습니다.");
        this.id = id;
        this.member = Objects.requireNonNull(member);
        this.items = List.copyOf(items);
        if (items.stream().map(OrderItem::product).distinct().count() != items.size())
            throw new IllegalArgumentException("같은 상품의 수량을 합쳐 주세요.");
        total = items.stream().map(OrderItem::calculateAmount).reduce(0L, Math::addExact);
        grade = member.getMembershipGrade();
        discount = grade.calculateDiscount(total);
        paid = total - discount;
        points = grade.calculatePoints(paid);
    }
    public void confirm() {
        if (confirmedAt != null) throw new IllegalArgumentException("이미 확정된 주문입니다.");
        for (OrderItem item : items) item.product().checkStock(item.quantity());
        Math.addExact(member.getPoints(), points);
        Math.addExact(member.getTotalPurchaseAmount(), total);
        for (OrderItem item : items) item.product().decreaseStock(item.quantity());
        confirmedAt = LocalDateTime.now();
        member.record(this);
    }
    public void cancel() {
        if (confirmedAt == null || cancelled) throw new IllegalArgumentException("취소할 수 없는 주문입니다.");
        for (OrderItem item : items) Math.addExact(item.product().getStock(), item.quantity());
        for (OrderItem item : items) item.product().restoreStock(item.quantity());
        member.reverse(this);
        cancelled = true;
    }
    public boolean isCancelled() { return cancelled; }
    public int getId() { return id; }
    public long getTotal() { return total; }
    public long getPaid() { return paid; }
    public long getPoints() { return points; }
    public List<OrderItem> getItems() { return items; }
    public String quote() {
        int discountRate = grade.appliedDiscountRate(total);
        int pointRate = grade.appliedPointRate(paid);
        String cap = discount < grade.percent(total, discountRate) ? " · 할인 한도 적용" : "";
        return """
                적용 등급: %s
                할인 전 상품 합계: %,d원
                등급 할인 (%d%%): -%,d원%s
                최종 결제금액: %,d원
                포인트 적립 (%d%%): +%,dP""".formatted(
                grade.getGradeName(), total, discountRate, discount, cap, paid, pointRate, points);
    }
    public String toString() {
        return "%d. %s | %,d원 | %s".formatted(id, confirmedAt, paid, cancelled ? "취소 완료" : "주문 완료");
    }
}
