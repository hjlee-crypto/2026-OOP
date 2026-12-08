final class CartItem extends PurchaseItem {
    CartItem(Product product, int quantity) { super(product, quantity); }

    Product getItem() { return product(); }
    int getQuantity() { return quantity(); }
    void changeQuantity(int quantity) { setQuantity(quantity); }
    @Override
    int unitPrice() { return product().getPrice(); }
}