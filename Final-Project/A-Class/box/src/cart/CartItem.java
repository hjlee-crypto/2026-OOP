package cart;

import product.Product;

/** 장바구니에 담긴 상품 1종류와 그 수량 */
public class CartItem {
    private final Product product;
    private int quantity;

    /** 수량 검사는 Cart가 담기 전에 끝낸다. */
    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    /**
     * 소계 = 판매가 x 수량.
     * product가 NormalProduct인지 DiscountProduct인지 몰라도
     * getFinalPrice()를 호출하면 각자 맞는 가격이 나온다. (다형성)
     */
    public int getSubtotal() {
        return product.getFinalPrice() * quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    /** 수량이 1보다 작으면 false */
    public boolean setQuantity(int quantity) {
        if (quantity <= 0) {
            return false;
        }
        this.quantity = quantity;
        return true;
    }
}
