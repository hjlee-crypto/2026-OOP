package order;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 주문 1건: 주문 상품 목록, 총액, 상태 */
public class Order {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final int id;
    private final List<OrderItem> items;
    private final LocalDateTime orderedAt;
    private OrderStatus status;

    public Order(int id, List<OrderItem> items) {
        this.id = id;
        this.items = new ArrayList<>(items);
        this.orderedAt = LocalDateTime.now();
        this.status = OrderStatus.ORDERED;
    }

    public int getTotalPrice() {
        int total = 0;
        for (OrderItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    /** 주문 취소: 재고를 복구하고 상태를 바꾼다. 이미 취소된 주문이면 false */
    public boolean cancel() {
        if (status == OrderStatus.CANCELED) {
            return false;
        }
        for (OrderItem item : items) {
            item.restoreStock();
        }
        status = OrderStatus.CANCELED;
        return true;
    }

    public String getDetail() {
        StringBuilder sb = new StringBuilder();
        sb.append("주문 번호 ").append(id)
          .append(" | ").append(orderedAt.format(FORMAT))
          .append(" | ").append(status.getLabel()).append("\n");
        for (OrderItem item : items) {
            sb.append(String.format("  - %s x %d개 = %,d원%n",
                    item.getProductName(), item.getQuantity(), item.getSubtotal()));
        }
        sb.append(String.format("  총액: %,d원", getTotalPrice()));
        return sb.toString();
    }

    public int getId() {
        return id;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
