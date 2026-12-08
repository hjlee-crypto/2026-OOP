import java.util.Objects;

abstract class PurchaseItem {
    private final Product product;
    private int quantity;

    PurchaseItem(Product product, int quantity) {
        this.product = Objects.requireNonNull(product);
        setQuantity(quantity);
    }

    final Product product() { return product; }
    final int quantity() { return quantity; }

    final void setQuantity(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("수량은 1 이상이어야 합니다.");
        this.quantity = quantity;
    }

    abstract int unitPrice();

    final long calculateAmount() {
        return (long) unitPrice() * quantity;
    }
}