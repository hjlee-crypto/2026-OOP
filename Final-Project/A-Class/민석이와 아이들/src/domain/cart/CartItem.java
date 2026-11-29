package domain.cart;

import domain.product.Product;

/**
 * 장바구니에 담긴 개별 상품 항목(상품 객체 + 주문 수량)을 관리하는 클래스.
 */
public class CartItem {

    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("상품 정보가 없습니다.");
        }
        if (!product.isSellable()) {
            throw new IllegalStateException("현재 판매할 수 없는 상품입니다: " + product.getName());
        }
        validateQuantity(product, quantity);

        this.product = product;
        this.quantity = quantity;
    }

    /** 동일 상품을 장바구니에 추가할 때 기존 수량에 합산 */
    public void addQuantity(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("추가할 수량은 1개 이상이어야 합니다.");
        }
        if (!product.isSellable()) {
            throw new IllegalStateException("현재 판매할 수 없는 상품입니다: " + product.getName());
        }
        int nextQuantity = this.quantity + amount;
        validateQuantity(this.product, nextQuantity);
        this.quantity = nextQuantity;
    }

    /** 장바구니 내 수량을 지정한 값으로 직접 변경 */
    public void setQuantity(int newQuantity) {
        if (!product.isSellable()) {
            throw new IllegalStateException("현재 판매할 수 없는 상품입니다: " + product.getName());
        }
        validateQuantity(this.product, newQuantity);
        this.quantity = newQuantity;
    }

    /** 수량 및 재고 초과 여부 공통 검증 */
    private void validateQuantity(Product target, int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("수량은 1개 이상이어야 합니다.");
        }
        if (qty > target.getStock()) {
            throw new IllegalStateException(
                    "재고가 부족합니다: " + target.getName()
                            + " (현재 재고 " + target.getStock() + "개, 요청 " + qty + "개)"
            );
        }
    }

    /** 해당 항목의 상품 금액 소계 (할인 적용 표시가격 × 수량) */
    public int getSubtotalPrice() {
        return product.getDisplayPrice() * quantity;
    }

    /** 해당 항목의 배송비 (ProductCategory 및 자식 클래스 정책 반영) */
    public int getShippingFee() {
        return product.getShippingFee();
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }

    @Override
    public String toString() {
        return String.format("[ID:%d] %s | %,d원 × %d개 = %,d원 (배송비 %,d원)",
                product.getId(),
                product.getName(),
                product.getDisplayPrice(),
                quantity,
                getSubtotalPrice(),
                getShippingFee());
    }
}