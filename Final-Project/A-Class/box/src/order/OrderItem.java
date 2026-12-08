package order;

import product.Product;

/**
 * 주문된 상품 1종류.
 * 주문 후에 상품 가격이 바뀌어도 주문 금액은 그대로여야 하므로
 * 주문 시점의 이름과 가격을 따로 저장해 둔다.
 */
public class OrderItem {
    private final Product product;     // 취소 시 재고 복구에 사용
    private final String productName;  // 주문 시점 이름
    private final int unitPrice;       // 주문 시점 판매가
    private final int quantity;

    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.productName = product.getName();
        this.unitPrice = product.getFinalPrice();
        this.quantity = quantity;
    }

    public int getSubtotal() {
        return unitPrice * quantity;
    }

    /** 주문 취소 시 재고를 되돌린다 */
    public void restoreStock() {
        product.increaseStock(quantity);
    }

    public String getProductName() {
        return productName;
    }

    public int getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }
}
