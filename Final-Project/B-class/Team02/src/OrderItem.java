final class OrderItem extends PurchaseItem {
    private final String name;
    private final int price;

    OrderItem(Product product, int quantity) {
        super(product, quantity);
        name = product.getName();
        price = product.getPrice();
    }

    @Override
    int unitPrice() { return price; }

    @Override
    public String toString() {
        return "%s × %d | 주문 단가 %,d원".formatted(name, quantity(), price);
    }
}