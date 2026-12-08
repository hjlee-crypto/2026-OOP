import java.util.ArrayList;
import java.util.List;

public class Cart {
    private final List<CartItem> items = new ArrayList<>();

    public void addItem(Product product, int quantity) {
        product.checkStock(quantity);
        CartItem item = find(product.getId());
        if (item == null) items.add(new CartItem(product, quantity));
        else {
            int combined = Math.addExact(item.getQuantity(), quantity);
            product.checkStock(combined);
            item.changeQuantity(combined);
        }
    }
    public void changeQuantity(int productId, int quantity) {
        CartItem item = find(productId);
        if (item == null) throw new IllegalArgumentException("장바구니에 없는 상품입니다.");
        if (quantity == 0) items.remove(item);
        else {
            item.product().checkStock(quantity);
            item.changeQuantity(quantity);
        }
    }
    private CartItem find(int productId) {
        return items.stream().filter(item -> item.getItem().getId() == productId).findFirst().orElse(null);
    }
    public void removeItem(int productId) { changeQuantity(productId, 0); }
    public List<CartItem> getItems() { return List.copyOf(items); }
    public long calculateTotalAmount() { return items.stream().map(CartItem::calculateAmount).reduce(0L, Math::addExact); }
    public void clear() { items.clear(); }
}
