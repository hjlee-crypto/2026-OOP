package cart;

import product.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 장바구니: 상품 담기, 제거, 수량 변경, 총액 계산. 실패하면 false */
public class Cart {
    private final List<CartItem> items = new ArrayList<>();

    /**
     * 이미 담긴 상품이면 수량만 늘린다.
     * 수량이 1보다 작거나, 합친 수량이 재고보다 많으면 false
     */
    public boolean addProduct(Product product, int quantity) {
        if (quantity <= 0) {
            return false;
        }
        CartItem existing = findItem(product.getId());
        int totalQuantity = quantity;
        if (existing != null) {
            totalQuantity += existing.getQuantity();
        }
        if (!product.hasStock(totalQuantity)) {
            return false;
        }
        if (existing == null) {
            items.add(new CartItem(product, quantity));
        } else {
            existing.setQuantity(totalQuantity);
        }
        return true;
    }

    /** 장바구니에 없는 상품이면 false */
    public boolean removeProduct(int productId) {
        CartItem item = findItem(productId);
        if (item == null) {
            return false;
        }
        items.remove(item);
        return true;
    }

    /** 장바구니에 없거나, 새 수량이 1보다 작거나 재고보다 많으면 false */
    public boolean changeQuantity(int productId, int newQuantity) {
        CartItem item = findItem(productId);
        if (item == null || !item.getProduct().hasStock(newQuantity)) {
            return false;
        }
        return item.setQuantity(newQuantity);
    }

    public boolean contains(int productId) {
        return findItem(productId) != null;
    }

    public int getTotalPrice() {
        int total = 0;
        for (CartItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void clear() {
        items.clear();
    }

    private CartItem findItem(int productId) {
        for (CartItem item : items) {
            if (item.getProduct().getId() == productId) {
                return item;
            }
        }
        return null;
    }
}
