public class Product {
    private final int id;
    private final String sellerId;
    private String name;
    private int price, stock;
    private boolean active = true;

    public Product(int id, String sellerId, String name, int price, int stock) {
        this.id = id;
        this.sellerId = sellerId;
        edit(name, price);
        setStock(stock);
    }

    public void edit(String name, int price) {
        if (name.isBlank() || price <= 0) throw new IllegalArgumentException("상품명과 가격을 확인하세요.");
        this.name = name;
        this.price = price;
    }
    public void setStock(int stock) {
        if (stock < 0) throw new IllegalArgumentException("재고는 0 이상이어야 합니다.");
        this.stock = stock;
    }
    public void checkStock(int quantity) {
        if (!active || quantity <= 0 || quantity > stock)
            throw new IllegalArgumentException(name + "의 판매 상태와 재고를 확인하세요.");
    }
    public void decreaseStock(int quantity) {
        checkStock(quantity);
        stock -= quantity;
    }
    public void restoreStock(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("복구 수량을 확인하세요.");
        stock = Math.addExact(stock, quantity);
    }
    public void setActive(boolean active) { this.active = active; }
    public boolean getSale() { return active; }
    public boolean isSoldOut() { return stock == 0; }
    public int getId() { return id; }
    public String getSellerId() { return sellerId; }
    public String getName() { return name; }
    public int getPrice() { return price; }
    public int getStock() { return stock; }
    public String toString() {
        return "%s | %,d원 | 재고 %d%s".formatted(
                name, price, stock, active ? "" : " | 판매 중지");
    }
}
