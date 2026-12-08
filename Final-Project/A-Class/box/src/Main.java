import cart.Cart;
import cart.CartItem;
import order.Order;
import order.OrderManager;
import product.Product;
import product.ProductManager;

import java.util.List;
import java.util.Scanner;

/**
 * 프로그램 시작점이자 콘솔 화면 담당.
 * Main은 메뉴 출력과 입력만 처리하고, 실제 기능은
 * ProductManager, Cart, OrderManager 객체에게 맡긴다.
 * 각 객체는 성공/실패를 true·false 또는 객체·null로 알려 주고,
 * Main은 그 결과를 if로 확인해서 알맞은 메시지를 출력한다.
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final ProductManager productManager = new ProductManager();
    private static final Cart cart = new Cart();
    private static final OrderManager orderManager = new OrderManager();

    public static void main(String[] args) {
        addSampleProducts();

        while (true) {
            System.out.println("\n===== 쇼핑몰 관리 시스템 =====");
            System.out.println("1. 상품 관리");
            System.out.println("2. 장바구니");
            System.out.println("3. 주문");
            System.out.println("0. 종료");
            int menu = readInt("메뉴 선택: ");

            switch (menu) {
                case 1 -> productMenu();
                case 2 -> cartMenu();
                case 3 -> orderMenu();
                case 0 -> {
                    System.out.println("프로그램을 종료합니다.");
                    return;
                }
                default -> System.out.println("잘못된 메뉴 번호입니다.");
            }
        }
    }

    /** 시연용 기본 상품 */
    private static void addSampleProducts() {
        productManager.addNormalProduct("볼펜", 1500, 100);
        productManager.addNormalProduct("노트", 3000, 50);
        productManager.addDiscountProduct("무선 마우스", 25000, 10, 20);
        productManager.addDiscountProduct("키보드", 50000, 5, 10);
    }

    // ===================== 상품 관리 =====================

    private static void productMenu() {
        while (true) {
            System.out.println("\n--- 상품 관리 ---");
            System.out.println("1. 상품 등록");
            System.out.println("2. 상품 목록");
            System.out.println("3. 상품 상세 조회");
            System.out.println("4. 상품 정보 수정");
            System.out.println("5. 상품 삭제");
            System.out.println("0. 이전 메뉴");
            int menu = readInt("선택: ");

            switch (menu) {
                case 1 -> registerProduct();
                case 2 -> printProductList();
                case 3 -> showProductDetail();
                case 4 -> updateProduct();
                case 5 -> deleteProduct();
                case 0 -> {
                    return;
                }
                default -> System.out.println("잘못된 메뉴 번호입니다.");
            }
        }
    }

    private static void registerProduct() {
        int type = readInt("상품 종류 (1. 일반  2. 할인): ");
        if (type != 1 && type != 2) {
            System.out.println("[오류] 1 또는 2를 입력하세요.");
            return;
        }
        String name = readLine("상품 이름: ");
        int price = readInt("정가(원): ");
        int stock = readInt("재고 수량: ");

        Product product;
        if (type == 1) {
            product = productManager.addNormalProduct(name, price, stock);
        } else {
            int rate = readInt("할인율(%, 1~90): ");
            product = productManager.addDiscountProduct(name, price, stock, rate);
        }

        if (product == null) {
            System.out.println("[오류] 등록 실패: 이름은 비어 있으면 안 되고, 가격은 1원 이상, "
                    + "재고는 0개 이상, 할인율은 1~90%여야 합니다.");
            return;
        }
        System.out.println("등록 완료: " + product.getSummary());
    }

    private static void printProductList() {
        if (productManager.isEmpty()) {
            System.out.println("등록된 상품이 없습니다.");
            return;
        }
        // List<Product>에는 NormalProduct와 DiscountProduct가 섞여 있지만
        // 같은 getSummary()로 처리할 수 있다. (다형성)
        for (Product product : productManager.getAllProducts()) {
            System.out.println(product.getSummary());
        }
    }

    private static void showProductDetail() {
        int id = readInt("조회할 상품 번호: ");
        Product product = productManager.findById(id);
        if (product == null) {
            System.out.println("[오류] " + id + "번 상품이 없습니다.");
            return;
        }
        System.out.println(product.getDetail());
    }

    private static void updateProduct() {
        int id = readInt("수정할 상품 번호: ");
        Product product = productManager.findById(id);
        if (product == null) {
            System.out.println("[오류] " + id + "번 상품이 없습니다.");
            return;
        }
        System.out.println("현재 정보: " + product.getSummary());
        String name = readLine("새 이름: ");
        int price = readInt("새 정가(원): ");
        int stock = readInt("새 재고 수량: ");

        if (productManager.updateProduct(id, name, price, stock)) {
            System.out.println("수정 완료: " + product.getSummary());
        } else {
            System.out.println("[오류] 수정 실패: 이름은 비어 있으면 안 되고, 가격은 1원 이상, 재고는 0개 이상이어야 합니다.");
        }
    }

    private static void deleteProduct() {
        int id = readInt("삭제할 상품 번호: ");
        Product removed = productManager.removeProduct(id);
        if (removed == null) {
            System.out.println("[오류] " + id + "번 상품이 없습니다.");
            return;
        }
        cart.removeProduct(id); // 장바구니에 담겨 있었다면 함께 뺀다 (없으면 false, 무시)
        System.out.println("삭제 완료: " + removed.getName());
    }

    // ===================== 장바구니 =====================

    private static void cartMenu() {
        while (true) {
            System.out.println("\n--- 장바구니 ---");
            System.out.println("1. 상품 담기");
            System.out.println("2. 상품 제거");
            System.out.println("3. 수량 변경");
            System.out.println("4. 장바구니 보기 (총액)");
            System.out.println("0. 이전 메뉴");
            int menu = readInt("선택: ");

            switch (menu) {
                case 1 -> addToCart();
                case 2 -> removeFromCart();
                case 3 -> changeCartQuantity();
                case 4 -> printCart();
                case 0 -> {
                    return;
                }
                default -> System.out.println("잘못된 메뉴 번호입니다.");
            }
        }
    }

    private static void addToCart() {
        printProductList();
        int id = readInt("담을 상품 번호: ");
        Product product = productManager.findById(id);
        if (product == null) {
            System.out.println("[오류] " + id + "번 상품이 없습니다.");
            return;
        }
        int quantity = readInt("수량: ");
        if (cart.addProduct(product, quantity)) {
            System.out.println(product.getName() + " " + quantity + "개를 담았습니다.");
        } else {
            System.out.println("[오류] 수량은 1 이상이어야 하고, 장바구니 수량을 합쳐 재고("
                    + product.getStock() + "개)를 넘을 수 없습니다.");
        }
    }

    private static void removeFromCart() {
        int id = readInt("제거할 상품 번호: ");
        if (cart.removeProduct(id)) {
            System.out.println("제거했습니다.");
        } else {
            System.out.println("[오류] 장바구니에 " + id + "번 상품이 없습니다.");
        }
    }

    private static void changeCartQuantity() {
        int id = readInt("수량을 바꿀 상품 번호: ");
        if (!cart.contains(id)) {
            System.out.println("[오류] 장바구니에 " + id + "번 상품이 없습니다.");
            return;
        }
        int quantity = readInt("새 수량: ");
        if (cart.changeQuantity(id, quantity)) {
            System.out.println("수량을 변경했습니다.");
        } else {
            System.out.println("[오류] 수량은 1 이상, 재고("
                    + productManager.findById(id).getStock() + "개) 이하여야 합니다.");
        }
    }

    private static void printCart() {
        if (cart.isEmpty()) {
            System.out.println("장바구니가 비어 있습니다.");
            return;
        }
        for (CartItem item : cart.getItems()) {
            Product p = item.getProduct();
            System.out.printf("[%d] %s | %,d원 x %d개 = %,d원%n",
                    p.getId(), p.getName(), p.getFinalPrice(), item.getQuantity(), item.getSubtotal());
        }
        System.out.printf("총액: %,d원%n", cart.getTotalPrice());
    }

    // ===================== 주문 =====================

    private static void orderMenu() {
        while (true) {
            System.out.println("\n--- 주문 ---");
            System.out.println("1. 장바구니 상품 주문");
            System.out.println("2. 주문 내역 조회");
            System.out.println("3. 주문 취소");
            System.out.println("0. 이전 메뉴");
            int menu = readInt("선택: ");

            switch (menu) {
                case 1 -> placeOrder();
                case 2 -> printOrders();
                case 3 -> cancelOrder();
                case 0 -> {
                    return;
                }
                default -> System.out.println("잘못된 메뉴 번호입니다.");
            }
        }
    }

    private static void placeOrder() {
        printCart();
        if (cart.isEmpty()) {
            return;
        }
        String answer = readLine("주문하시겠습니까? (y/n): ");
        if (!answer.equalsIgnoreCase("y")) {
            System.out.println("주문을 진행하지 않았습니다.");
            return;
        }

        Order order = orderManager.placeOrder(cart);
        if (order == null) {
            CartItem shortage = orderManager.findOutOfStockItem(cart);
            System.out.println("[오류] " + shortage.getProduct().getName() + "의 재고가 부족합니다. (현재 재고: "
                    + shortage.getProduct().getStock() + "개) 장바구니 수량을 바꿔 주세요.");
            return;
        }
        System.out.println("주문 완료!");
        System.out.println(order.getDetail());
    }

    private static void printOrders() {
        List<Order> orders = orderManager.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("주문 내역이 없습니다.");
            return;
        }
        for (Order order : orders) {
            System.out.println(order.getDetail());
        }
    }

    private static void cancelOrder() {
        int id = readInt("취소할 주문 번호: ");
        if (orderManager.findById(id) == null) {
            System.out.println("[오류] " + id + "번 주문이 없습니다.");
            return;
        }
        if (orderManager.cancelOrder(id)) {
            System.out.println(id + "번 주문을 취소하고 재고를 복구했습니다.");
        } else {
            System.out.println("[오류] 이미 취소된 주문입니다.");
        }
    }

    // ===================== 입력 도우미 =====================

    /** 숫자가 입력될 때까지 다시 묻는다 (잘못된 입력 처리) */
    private static int readInt(String message) {
        while (true) {
            String line = readLine(message);
            if (isNumber(line)) {
                return Integer.parseInt(line);
            }
            System.out.println("[오류] 숫자를 입력하세요.");
        }
    }

    /**
     * 문자열이 정수로 바꿀 수 있는 숫자인지 한 글자씩 검사한다.
     * 맨 앞의 '-'는 허용하고, int 범위를 넘지 않도록 숫자는 9자리까지만 허용한다.
     */
    private static boolean isNumber(String text) {
        int start = 0;
        if (text.startsWith("-")) {
            start = 1;
        }
        int digitCount = text.length() - start;
        if (digitCount < 1 || digitCount > 9) {
            return false;
        }
        for (int i = start; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static String readLine(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }
}
