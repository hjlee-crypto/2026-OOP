package order;

/** 주문 상태 */
public enum OrderStatus {
    ORDERED("주문 완료"),
    CANCELED("주문 취소");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
