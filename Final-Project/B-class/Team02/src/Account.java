import java.util.ArrayList;
import java.util.List;

public final class Account {
    private final String accountId;
    private final String passwordHash;
    private String name;
    private long points, totalPurchaseAmount;
    private MembershipGrade grade = NormalGrade.INSTANCE;
    private final Cart cart = new Cart();
    private final List<Order> orders = new ArrayList<>();

    Account(String id, String password, String name) {
        if (id.isBlank() || password.isBlank() || name.isBlank())
            throw new IllegalArgumentException("아이디, 비밀번호, 이름을 입력하세요.");
        accountId = id;
        passwordHash = digest(password);
        this.name = name;
    }
    private static String digest(String value) {
        try {
            return java.util.Base64.getEncoder().encodeToString(java.security.MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException error) {
            throw new IllegalStateException(error);
        }
    }
    public String getAccountId() { return accountId; }
    public String getName() { return name; }
    public boolean verifyPassword(String password) { return passwordHash.equals(digest(password)); }
    public void changeName(String name) {
        if (name.isBlank()) throw new IllegalArgumentException("이름을 입력하세요.");
        this.name = name;
    }
    long getPoints() { return points; }
    long getTotalPurchaseAmount() { return totalPurchaseAmount; }
    MembershipGrade getMembershipGrade() { return grade; }
    Cart getCart() { return cart; }

    void addToCart(Product product, int quantity) {
        checkSeller(product);
        cart.addItem(product, quantity);
    }

    private void checkSeller(Product product) {
        if (accountId.equals(product.getSellerId())) {
            throw new IllegalArgumentException("내가 등록한 상품은 구매할 수 없습니다.");
        }
    }

    private Order prepareProduct(Product product, int quantity) {
        checkSeller(product);
        product.checkStock(quantity);
        return new Order(orders.size() + 1, this, List.of(new OrderItem(product, quantity)));
    }

    private Order prepareCart() {
        List<OrderItem> items = new ArrayList<>();
        for (CartItem item : cart.getItems()) {
            checkSeller(item.product());
            item.product().checkStock(item.quantity());
            items.add(new OrderItem(item.product(), item.quantity()));
        }
        return new Order(orders.size() + 1, this, items);
    }

    String quoteProduct(Product product, int quantity) {
        return prepareProduct(product, quantity).quote();
    }

    String quoteCart() { return prepareCart().quote(); }

    String buyProduct(Product product, int quantity) {
        Order order = prepareProduct(product, quantity);
        order.confirm();
        return order.toString();
    }

    String buyCart() {
        Order order = prepareCart();
        order.confirm();
        cart.clear();
        return order.toString();
    }

    List<String> orderSummaries() {
        return orders.stream().filter(order -> !order.isCancelled()).map(Order::toString).toList();
    }

    String orderDetails(int id) {
        Order order = findOrder(id);
        StringBuilder detail = new StringBuilder(order.toString()).append("\n").append(order.quote());
        for (OrderItem item : order.getItems()) detail.append("\n  ").append(item);
        return detail.toString();
    }

    void cancelOrder(int id) { findOrder(id).cancel(); }

    private Order findOrder(int id) {
        if (id <= 0 || id > orders.size()) throw new IllegalArgumentException("내 주문 번호를 확인하세요.");
        Order order = orders.get(id - 1);
        if (order.isCancelled()) throw new IllegalArgumentException("이미 취소된 주문입니다.");
        return order;
    }

    void record(Order order) {
        orders.add(order);
        points += order.getPoints();
        totalPurchaseAmount += order.getTotal();
        updateGrade();
    }

    void reverse(Order order) {
        points -= order.getPoints();
        totalPurchaseAmount -= order.getTotal();
        updateGrade();
    }

    private void updateGrade() {
        grade = totalPurchaseAmount >= 100_000 ? GoldGrade.INSTANCE
                : totalPurchaseAmount >= 50_000 ? SilverGrade.INSTANCE : NormalGrade.INSTANCE;
    }
}
